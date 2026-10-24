package com.malliina.http

import cats.effect.Async
import cats.effect.kernel.Resource
import cats.syntax.all.{toFlatMapOps, toFunctorOps}
import com.malliina.http.EmberHttpClient.requestFor
import com.malliina.http.HttpHeaders
import com.malliina.storage.{StorageLong, StorageSize}
import fs2.io.file.{Files, Path}
import fs2.io.net.Network
import io.circe.syntax.EncoderOps
import io.circe.{Decoder, Encoder, Json}
import org.http4s.circe.CirceInstances
import org.http4s.client.Client
import org.http4s.ember.client.EmberClientBuilder
import org.http4s.{Header, Headers, Method, Request, Uri, UrlForm}
import org.typelevel.ci.CIString

import java.nio.charset.StandardCharsets
import java.nio.file.{Files as JFiles, Path as JPath}

object EmberHttpClient:
  def default[F[_]: {Async, Network}]: Resource[F, EmberHttpClient[F]] = EmberClientBuilder
    .default[F]
    .build
    .map: c =>
      EmberHttpClient[F](c)

  def requestFor[F[_]](url: FullUrl, headers: Map[String, String]): Request[F] =
    Request[F](
      uri = Uri.unsafeFromString(url.url),
      headers = Headers(headers.toList.map((k, v) => Header.Raw(CIString(k), v))*)
    )

class EmberHttpClient[F[_]: Async](client: Client[F])
  extends SimpleHttpClient[F]
  with CirceInstances:
  val F = Async[F]

  override def getAs[T: Decoder](url: FullUrl, headers: Map[String, String]): F[T] =
    get(url, headers).flatMap(r => parse[T](r, url))

  override def get(url: FullUrl, headers: Map[String, String]): F[HttpResponse] =
    execute(requestFor[F](url, headers))

  override def postAs[W: Encoder, T: Decoder](
    url: FullUrl,
    json: W,
    headers: Map[String, String]
  ): F[T] = postJson(url, json.asJson, headers).flatMap(r => parse[T](r, url))

  override def putAs[W: Encoder, T: Decoder](
    url: FullUrl,
    json: W,
    headers: Map[String, String]
  ): F[T] = putJson(url, json.asJson, headers).flatMap(r => parse[T](r, url))

  override def postFormAs[T: Decoder](
    url: FullUrl,
    form: Map[String, String],
    headers: Map[String, String]
  ): F[T] = postForm(url, form, headers).flatMap(r => parse[T](r, url))

  override def postString(
    url: FullUrl,
    string: String,
    mediaType: String,
    headers: Map[String, String]
  ): F[HttpResponse] =
    postPut(Method.POST, url, headers, mediaType, makeBody(string))

  override def putJson(url: FullUrl, json: Json, headers: Map[String, String]): F[HttpResponse] =
    postPut(Method.PUT, url, headers, HttpHeaders.application.json, makeBody(json.noSpaces))

  override def postFile(
    url: FullUrl,
    mediaType: String,
    file: JPath,
    headers: Map[String, String]
  ): F[HttpResponse] =
    val body = fs2.Stream.emits[F, Byte](JFiles.readAllBytes(file))
    postPut(Method.POST, url, headers, mediaType, body)

  override def postForm(
    url: FullUrl,
    form: Map[String, String],
    headers: Map[String, String]
  ): F[HttpResponse] =
    val body = UrlForm(form.toList*)
    val req = requestFor[F](url, headers).withEntity(body).withMethod(Method.POST)
    execute(req)

  override def postBytes(
    url: FullUrl,
    bytes: Array[Byte],
    headers: Map[String, String]
  ): F[HttpResponse] =
    val body = fs2.Stream.emits[F, Byte](bytes)
    val req = requestFor(url, headers).withEntity(body).withMethod(Method.POST)
    execute(req)

  private def postPut(
    method: Method,
    url: FullUrl,
    headers: Map[String, String],
    mediaType: String,
    body: fs2.Stream[F, Byte]
  ) =
    val hs = Map(HttpHeaders.`Content-Type` -> mediaType) ++ headers
    val req = requestFor(url, hs).withEntity(body).withMethod(method)
    execute(req)

  override def downloadFile(url: FullUrl, to: JPath, headers: Map[String, String]): F[JPath] =
    download(url, to, headers).flatMap: e =>
      e.fold(
        err => F.raiseError(err.toException),
        ok => F.pure(to)
      )

  override def download(
    url: FullUrl,
    to: JPath,
    headers: Map[String, String]
  ): F[Either[StatusError, StorageSize]] =
    val req = requestFor[F](url, headers)
    client
      .run(req)
      .use: res =>
        if res.status.isSuccess then
          val fsPath = Path(to.toAbsolutePath.toString)
          res.body
            .through(Files[F].writeAll(fsPath))
            .compile
            .drain
            .flatMap(_ => Files[F].size(fsPath).map(l => Right(l.bytes)))
        else
          EmberHttpResponse
            .from(res)
            .map: emberResponse =>
              Left(StatusError(emberResponse, url))

  private def makeBody(s: String): fs2.Stream[F, Byte] =
    fs2.Stream.emits[F, Byte](s.getBytes(StandardCharsets.UTF_8))

  private def execute(req: Request[F]): F[HttpResponse] =
    client.run(req).use(res => EmberHttpResponse.from(res).map(identity))

  private def parse[T: Decoder](response: HttpResponse, url: FullUrl): F[T] =
    if response.isSuccess then
      response
        .parse[T]
        .fold(
          err => F.raiseError(JsonError(err, response, url).toException),
          ok => F.pure(ok)
        )
    else F.raiseError(StatusError(response, url).toException)
