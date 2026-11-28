package com.malliina.logstreams.client

import cats.effect.{Resource, Sync}
import cats.effect.kernel.Async
import cats.effect.std.Dispatcher
import cats.implicits.{toFlatMapOps, toFunctorOps}
import com.malliina.http.HttpClient
import com.malliina.logback.LogbackUtils
import com.malliina.values.{ErrorMessage, Readable, Username}

import scala.concurrent.duration.FiniteDuration

object LogstreamsUtils:
  def resource[F[_]: Async](
    conf: LogstreamsConf,
    d: Dispatcher[F],
    http: HttpClient[F]
  ): Resource[F, Unit] =
    Resource.make(install(conf, d, http))(_ => Sync[F].delay(LogbackUtils.loggerContext.stop()))

  def installIfEnabled[F[_]: Async](
    defaultUser: Username,
    userAgent: String,
    emitInterval: FiniteDuration,
    d: Dispatcher[F],
    http: HttpClient[F]
  ): F[Boolean] =
    if LogstreamsConf.isEnabled then
      LogstreamsConf
        .read(defaultUser, userAgent, emitInterval)
        .fold(
          err => Async[F].raiseError(IllegalArgumentException(err.message)),
          ok => install(ok, d, http)
        )
        .map(_ => true)
    else Async[F].pure(false)

  def install[F[_]: Async](
    conf: LogstreamsConf,
    d: Dispatcher[F],
    http: HttpClient[F]
  ): F[Unit] =
    val lc = LogbackUtils.loggerContext
    FS2Appender
      .default(
        d,
        http,
        conf.emitInterval,
        Map(HttpUtil.UserAgent -> conf.userAgent)
      )
      .flatMap: appender =>
        Async[F].delay:
          appender.setContext(lc)
          appender.setName("LOGSTREAMS")
          appender.setEndpoint("wss://logs.malliina.com/ws/sources")
          appender.setUsername(conf.user.name)
          appender.setPassword(conf.pass.pass)
          appender.setEnabled(conf.enabled)
          LogbackUtils.installAppender(appender)

  def env[T: Readable](key: String): Either[ErrorMessage, T] =
    envOpt[T](key).getOrElse(Left(ErrorMessage(s"No $key environment variable set.")))

  def envOpt[T](key: String)(using r: Readable[T]): Option[Either[ErrorMessage, T]] =
    sys.env.get(key).map(s => r.read(s))
