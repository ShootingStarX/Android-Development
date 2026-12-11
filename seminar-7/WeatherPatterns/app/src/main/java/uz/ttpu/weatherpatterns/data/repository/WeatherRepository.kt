package uz.ttpu.weatherpatterns.data.repository

import uz.ttpu.weatherpatterns.data.api.WeatherApi
import uz.ttpu.weatherpatterns.data.model.Weather

class WeatherRepository(private val api: WeatherApi) {

    suspend fun getWeather(city: String): Result<Weather> {
        return try {
            val weather = api.fetchWeather(city)          // TODO 1
            Result.success(weather)                        // TODO 2
        } catch (e: IllegalArgumentException) {
            // TODO 3: only the "unknown city" error becomes a failure.
            // No runCatching { }: it would also swallow CancellationException
            // and break coroutine cancellation.
            Result.failure(e)
        }
    }
}
