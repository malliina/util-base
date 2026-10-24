package com.malliina.http

import cats.effect.{Async, Resource, Sync}
import com.malliina.storage.StorageSize
import io.circe.{Decoder, Encoder, Json}

import java.net.http.HttpClient as JHttpClient
import java.nio.file.Path
import scala.concurrent.duration.FiniteDuration

object HttpClient:
  def javaResource[F[_]: Sync](
    builder: JHttpClient.Builder
  ): Resource[F, JHttpClient] =
    Resource.make[F, JHttpClient](Sync[F].delay(builder.build()))(c => Sync[F].delay(()))
  def resource[F[_]: Async](
    builder: JHttpClient.Builder = JHttpClient.newBuilder(),
    defaultHeaders: Map[String, String] = Map.empty
  ): Resource[F, JavaHttpClient[F]] =
    javaResource(builder).map(javaClient => new JavaHttpClient(javaClient, defaultHeaders))

trait HttpClient[F[_]] extends SimpleHttpClient[F]:
  type Socket <: WebSocketOps[F]

  def socket(
    url: FullUrl,
    headers: Map[String, String]
  ): Resource[F, ReconnectingSocket[F, Socket]] = socket(url, headers, WebSocket.DefaultBackOff)

  def socket(
    url: FullUrl,
    headers: Map[String, String],
    backoffTime: FiniteDuration
  ): Resource[F, ReconnectingSocket[F, Socket]]
