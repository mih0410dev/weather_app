package com.example.weather_app;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
public class WeatherService {

    @Value("${api.key}")
    private String apiKey;

    private static final String API_URL = "https://api.openweathermap.org/data/2.5/weather";

    public WeatherData getWeather(String city) throws Exception {
        // Mã hóa tên thành phố để xử lý ký tự đặc biệt
        String encodedCity = URLEncoder.encode(city, StandardCharsets.UTF_8);
        String urlString = API_URL + "?q=" + encodedCity + "&appid=" + apiKey + "&units=metric&lang=vi";

        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        int responseCode = conn.getResponseCode();
        if (responseCode != 200) {
            throw new Exception("Không tìm thấy thành phố: " + city);
        }

        BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        String inputLine;
        StringBuilder response = new StringBuilder();

        while ((inputLine = in.readLine()) != null) {
            response.append(inputLine);
        }
        in.close();

        // Parse JSON
        JsonObject jsonObject = JsonParser.parseString(response.toString()).getAsJsonObject();

        WeatherData weatherData = new WeatherData();
        weatherData.setCity(jsonObject.get("name").getAsString());
        weatherData.setCountry(jsonObject.getAsJsonObject("sys").get("country").getAsString());

        JsonObject main = jsonObject.getAsJsonObject("main");
        weatherData.setTemperature(main.get("temp").getAsDouble());
        weatherData.setHumidity(main.get("humidity").getAsInt());

        JsonObject wind = jsonObject.getAsJsonObject("wind");
        weatherData.setWindSpeed(wind.get("speed").getAsDouble());

        JsonObject weather = jsonObject.getAsJsonArray("weather").get(0).getAsJsonObject();
        weatherData.setWeatherDescription(weather.get("description").getAsString());

        String iconCode = weather.get("icon").getAsString();
        weatherData.setWeatherIcon(getWeatherIcon(iconCode));

        return weatherData;
    }

    private String getWeatherIcon(String iconCode) {
        // Chuyển đổi icon code từ OpenWeatherMap sang Weather Icons
        switch (iconCode) {
            case "01d": return "wi wi-day-sunny";
            case "01n": return "wi wi-night-clear";
            case "02d": return "wi wi-day-cloudy";
            case "02n": return "wi wi-night-alt-cloudy";
            case "03d":
            case "03n": return "wi wi-cloud";
            case "04d":
            case "04n": return "wi wi-cloudy";
            case "09d":
            case "09n": return "wi wi-showers";
            case "10d": return "wi wi-day-rain";
            case "10n": return "wi wi-night-alt-rain";
            case "11d":
            case "11n": return "wi wi-thunderstorm";
            case "13d":
            case "13n": return "wi wi-snow";
            case "50d":
            case "50n": return "wi wi-fog";
            default: return "wi wi-day-sunny";
        }
    }
}