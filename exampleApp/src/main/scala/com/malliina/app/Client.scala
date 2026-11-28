package com.malliina.app

import cats.effect.IO
import com.malliina.http.UrlSyntax.url
import com.malliina.http.{EmberHttpClient, FullUrl}
import io.circe.Codec
import io.circe.syntax.EncoderOps

import java.nio.file.Paths

class Client:
  case class Health(version: String, gitHash: String) derives Codec.AsObject

  val url: FullUrl = url"https://api.malliina.com/health"

  val client = EmberHttpClient.default[IO]

  def execute: IO[Unit] = client.use: c =>
    c.getAs[Health](url)
      .flatMap: res =>
        IO.delay:
          println(s"$url: ${res.asJson}")

  def download() =
    client.use: c =>
      c.downloadFile(url, Paths.get("out.json"), Map.empty)
