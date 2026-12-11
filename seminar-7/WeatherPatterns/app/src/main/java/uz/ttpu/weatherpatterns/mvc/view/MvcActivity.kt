package uz.ttpu.weatherpatterns.mvc.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import uz.ttpu.weatherpatterns.di.WeatherModule
import uz.ttpu.weatherpatterns.mvc.controller.WeatherController
import uz.ttpu.weatherpatterns.mvc.model.WeatherModel
import uz.ttpu.weatherpatterns.ui.WeatherScreen

class MvcActivity : ComponentActivity(), WeatherView {

    private val model = WeatherModel(WeatherModule.repository)
    private val controller = WeatherController(model, view = this)
    private var status by mutableStateOf("Pick a city")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                WeatherScreen(status = status, onCitySelected = controller::onCitySelected)
            }
        }
    }

    // Why does render() take no parameters?
    // In the lecture's MVC the View is allowed to look at the Model directly. The Controller
    // only says "the Model changed, redraw yourself"; the View then READS isLoading, error and
    // weather from the Model itself. The Model still knows nothing about the View.
    //
    // What would change if the Controller passed the Weather into the View instead?
    // Then the View would no longer read the Model: it would only show what it is given, and
    // the Controller would have to decide what to show (loading, error or weather). That is
    // exactly the MVP style (View cannot access the Model, Presenter feeds it), so we would
    // have moved from MVC to MVP. The View would need separate methods such as
    // render(weather) / renderError(message), and the Controller would grow.
    override fun render() {
        status = when {
            model.isLoading -> "Loading…"
            model.error != null -> "Error: ${model.error}"
            model.weather != null -> model.weather!!.let {
                "${it.city}: ${it.temperatureC}°C, ${it.condition}"
            }
            else -> "Pick a city"
        }
    }
}
