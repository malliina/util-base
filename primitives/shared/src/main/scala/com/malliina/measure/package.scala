package com.malliina

package object measure:
  private val k = 1000L

  /** @param amount
    *   integer amount of some distance unit
    */
  implicit final class DistanceIntM(val amount: Int) extends AnyVal with DistanceConversionsM:
    protected def asMeters(multiplier: Double): Double = multiplier * amount

  implicit final class DistanceLongM(val amount: Long) extends AnyVal with DistanceConversionsM:
    protected def asMeters(multiplier: Double): Double = multiplier * amount

  implicit final class DistanceDoubleM(val amount: Double) extends AnyVal with DistanceConversionsM:
    protected def asMeters(multiplier: Double): Double = multiplier * amount

  trait DistanceConversionsM extends Any:
    protected def asDistance(multiplier: Double): DistanceM = new DistanceM(asMeters(multiplier))
    protected def asMeters(multiplier: Double): Double

    def mm: DistanceM = millimeters
    def millimeters: DistanceM = asDistance(1.0d / k.toDouble)
    def m: DistanceM = meters
    def meters: DistanceM = asDistance(1)
    def km: DistanceM = kilometers
    def kilometers: DistanceM = asDistance(k.toDouble)

  implicit final class SpeedIntM(private val amount: Int) extends AnyVal with SpeedConversionsM:
    protected def asMps(multiplier: Double): Double = multiplier * amount

  implicit final class SpeedLongM(private val amount: Long) extends AnyVal with SpeedConversionsM:
    protected def asMps(multiplier: Double): Double = multiplier * amount

  implicit final class SpeedDoubleM(private val amount: Double)
    extends AnyVal
    with SpeedConversionsM:
    protected def asMps(multiplier: Double): Double = multiplier * amount

  trait SpeedConversionsM extends Any:
    protected def asSpeed(multiplier: Double): SpeedM = new SpeedM(asMps(multiplier))

    protected def asMps(multiplier: Double): Double

    def `m/s`: SpeedM = metersPerSecond
    def mps: SpeedM = metersPerSecond
    def metersPerSecond: SpeedM = asSpeed(1)
    def kmh: SpeedM = asSpeed(1d / SpeedM.meterPerSecondInKmh)
    def kn: SpeedM = knots
    def knots: SpeedM = asSpeed(1d / SpeedM.meterPerSecondInKmh * SpeedM.knotInKmh)

  implicit final class TemperatureInt(private val amount: Int)
    extends AnyVal
    with TemperatureConversions:
    def celsius: Temperature = asCelsius(amount)
    def fahrenheit: Temperature = fromFahrenheit(amount)
    def kelvin: Temperature = fromKelvin(amount)

  implicit final class TemperatureLong(private val amount: Long)
    extends AnyVal
    with TemperatureConversions:
    def celsius: Temperature = asCelsius(amount.toDouble)
    def fahrenheit: Temperature = fromFahrenheit(amount.toDouble)
    def kelvin: Temperature = fromKelvin(amount.toDouble)

  implicit final class TemperatureDouble(private val amount: Double)
    extends AnyVal
    with TemperatureConversions:
    def celsius: Temperature = asCelsius(amount)
    def fahrenheit: Temperature = fromFahrenheit(amount)
    def kelvin: Temperature = fromKelvin(amount)

  trait TemperatureConversions extends Any:
    protected def asCelsius(celsius: Double): Temperature = new Temperature(celsius)
    protected def fromFahrenheit(f: Double): Temperature = asCelsius(
      Temperature.fahrenheitToCelsius(f)
    )
    protected def fromKelvin(k: Double): Temperature = asCelsius(Temperature.kelvinToCelsius(k))

  implicit final class DegreeDouble(private val amount: Double)
    extends AnyVal
    with DegreeConversions:
    def dd: DecimalDegrees = asDegree(amount)

  implicit final class DegreeInt(private val amount: Int) extends AnyVal with DegreeConversions:
    def dd: DecimalDegrees = asDegree(amount.toDouble)

  implicit final class DegreeLong(private val amount: Long) extends AnyVal with DegreeConversions:
    def dd: DecimalDegrees = asDegree(amount.toDouble)

  trait DegreeConversions extends Any:
    def asDegree(dd: Double): DecimalDegrees = new DecimalDegrees(dd)
