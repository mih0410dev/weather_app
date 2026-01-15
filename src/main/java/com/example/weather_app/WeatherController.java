package com.example.weather_app;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class WeatherController {

    @Autowired
    private WeatherService weatherService;

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/weather")
    public String weather(@RequestParam String city, Model model) {
        try {
            WeatherData weatherData = weatherService.getWeather(city);

            model.addAttribute("city", weatherData.getCity());
            model.addAttribute("country", weatherData.getCountry());
            model.addAttribute("weatherDescription", weatherData.getWeatherDescription());
            model.addAttribute("temperature", Math.round(weatherData.getTemperature()));
            model.addAttribute("humidity", weatherData.getHumidity());
            model.addAttribute("windSpeed", weatherData.getWindSpeed());
            model.addAttribute("weatherIcon", weatherData.getWeatherIcon());

        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
        }

        return "weather";
    }
}