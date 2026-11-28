package com.malliina.http

import cats.effect.Async
import org.http4s.Response
import cats.syntax.all.toFunctorOps
import java.nio.charset.{Charset, StandardCharsets}

object EmberHttpResponse:
  def from[F[_]: Async](inner: Response[F]): F[EmberHttpResponse[F]] =
    inner.body.compile.toList.map: bs =>
      EmberHttpResponse(inner, bs.toArray)

class EmberHttpResponse[F[_]](val inner: Response[F], bs: Array[Byte]) extends HttpResponse:
  override def charset: Charset = inner.charset.map(_.nioCharset).getOrElse(StandardCharsets.UTF_8)

  override def body: Array[Byte] = bs

  override def headers: Map[String, Seq[String]] =
    inner.headers.headers.foldLeft[Map[String, Seq[String]]](Map.empty)((acc, h) =>
      acc.updatedWith(h.name.toString)(opt => Option(opt.getOrElse(Nil) :+ h.value))
    )

  override def code: Int = inner.status.code
