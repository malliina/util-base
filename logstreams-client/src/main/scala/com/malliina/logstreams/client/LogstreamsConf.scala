package com.malliina.logstreams.client

import com.malliina.values.{ErrorMessage, Password, Username}

import scala.concurrent.duration.{DurationInt, FiniteDuration}

case class LogstreamsConf(
  enabled: Boolean,
  user: Username,
  pass: Password,
  userAgent: String,
  emitInterval: FiniteDuration
)

object LogstreamsConf:
  val DefaultEmitInterval: FiniteDuration = 1.second

  def isEnabled = sys.env.get("LOGSTREAMS_ENABLED").contains("true")

  def read(
    defaultUser: Username,
    userAgent: String,
    emitInterval: FiniteDuration = DefaultEmitInterval
  ): Either[ErrorMessage, LogstreamsConf] =
    for
      user <- LogstreamsUtils.envOpt[Username]("LOGSTREAMS_USER").getOrElse(Right(defaultUser))
      pass <- LogstreamsUtils.env[Password]("LOGSTREAMS_PASS")
    yield LogstreamsConf(
      isEnabled,
      user,
      pass,
      userAgent,
      emitInterval
    )
