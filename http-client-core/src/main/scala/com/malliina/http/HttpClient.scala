package com.malliina.http

import cats.effect.Resource

import scala.concurrent.duration.FiniteDuration

trait HttpClient[F[_]] extends SimpleHttpClient[F]:
  type Socket <: WebSocketOps[F]

  def socket(
    url: FullUrl,
    headers: Map[String, String]
  ): Resource[F, ReconnectingSocket[F, Socket]] =
    socket(url, headers, ReconnectingSocket.DefaultBackOff)

  def socket(
    url: FullUrl,
    headers: Map[String, String],
    backoffTime: FiniteDuration
  ): Resource[F, ReconnectingSocket[F, Socket]]
