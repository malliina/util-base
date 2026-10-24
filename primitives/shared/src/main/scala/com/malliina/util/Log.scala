package com.malliina.util

trait Log:
  def debug(msg: String): Unit
  def debug(msg: String, t: Throwable): Unit

  def info(msg: String): Unit
  def info(msg: String, t: Throwable): Unit

  def warn(msg: String): Unit
  def warn(msg: String, t: Throwable): Unit

  def error(msg: String): Unit
  def error(msg: String, t: Throwable): Unit
