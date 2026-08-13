package weatherapp;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;


/**
 * Handles communication with the OpenWeatherMap API.
 *
 * The service performs two major operations:
 *
 * 1. Converts a city name into geographic coordinates.
 * 2. Uses those coordinates to retrieve current weather and forecast data.
 */
public class WeatherService {

    private static final String API_KEY = "c5dad5bb196965fe249f27e0de286ff7";

    private static final String GEOCODING_URL =
            "https://api.openweathermap.org/geo/1.0/direct";

    private static final String CURRENT_WEATHER_URL =
            "https://api.openweathermap.org/data/2.5/weather";

    private static final String FORECAST_URL =
            "https://api.openweathermap.org/data/2.5/forecast";

    private final HttpClient httpClient;

    public WeatherService() {
        httpClient = HttpClient.newHttpClient();
    }

    /**
     * Retrieves weather information for the supplied city.
     */
    public WeatherData getWeather(String city)
            throws IOException, InterruptedException {

        validateApiKey();

        JsonObject location = findLocation(city);

        double latitude = location.get("lat").getAsDouble();
        double longitude = location.get("lon").getAsDouble();

        String locationName = location.get("name").getAsString();
        String country = location.has("country")
                ? location.get("country").getAsString()
                : "";

        WeatherData weatherData =
                getCurrentWeather(latitude, longitude);

        weatherData.setCityName(locationName);
        weatherData.setCountry(country);

        getForecast(latitude, longitude, weatherData);

        return weatherData;
    }

    /**
     * Finds geographic coordinates for a city name.
     */
    private JsonObject findLocation(String city)
            throws IOException, InterruptedException {

        String encodedCity =
                URLEncoder.encode(city, StandardCharsets.UTF_8);

        String url = GEOCODING_URL
                + "?q=" + encodedCity
                + "&limit=1"
                + "&appid=" + API_KEY;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException(
                    "OpenWeatherMap returned HTTP"
                            + response.statusCode()
                            +"\n\nResponse: "
                            + response.body());
        }

        JsonArray results =
                JsonParser.parseString(response.body())
                        .getAsJsonArray();

        if (results.isEmpty()) {
            throw new IOException(
                    "No matching location was found.");
        }

        return results.get(0).getAsJsonObject();
    }

    /**
     * Retrieves current weather information.
     */
    private WeatherData getCurrentWeather(
            double latitude,
            double longitude)
            throws IOException, InterruptedException {

        String url = CURRENT_WEATHER_URL
                + "?lat=" + latitude
                + "&lon=" + longitude
                + "&appid=" + API_KEY
                + "&units=metric";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Weather service returned HTTP "
                            + response.statusCode());
        }

        JsonObject root =
                JsonParser.parseString(response.body())
                        .getAsJsonObject();

        WeatherData data = new WeatherData();

        JsonObject main = root.getAsJsonObject("main");
        JsonObject wind = root.getAsJsonObject("wind");
        JsonObject system = root.getAsJsonObject("sys");

        JsonObject weather =
                root.getAsJsonArray("weather")
                        .get(0)
                        .getAsJsonObject();

        data.setTemperatureCelsius(
                main.get("temp").getAsDouble());

        data.setFeelsLikeCelsius(
                main.get("feels_like").getAsDouble());

        data.setHumidity(
                main.get("humidity").getAsInt());

        data.setWindSpeedMetersPerSecond(
                wind.get("speed").getAsDouble());

        data.setCondition(
                weather.get("main").getAsString());

        data.setDescription(
                weather.get("description")
                        .getAsString());

        data.setIconCode(
                weather.get("icon").getAsString());

        data.setSunrise(
                system.get("sunrise").getAsLong());

        data.setSunset(
                system.get("sunset").getAsLong());

        data.setTimezoneOffset(
                root.get("timezone").getAsInt());

        return data;
    }

    /**
     * Retrieves the short-term forecast.
     */
    private void getForecast(
            double latitude,
            double longitude,
            WeatherData weatherData)
            throws IOException, InterruptedException {

        String url = FORECAST_URL
                + "?lat=" + latitude
                + "&lon=" + longitude
                + "&appid=" + API_KEY
                + "&units=metric";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response =
                httpClient.send(
                        request,
                        HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException(
                    "Forecast service returned HTTP "
                            + response.statusCode());
        }

        JsonObject root =
                JsonParser.parseString(response.body())
                        .getAsJsonObject();

        JsonArray list =
                root.getAsJsonArray("list");

        /*
         * Five forecast entries are enough to provide a useful
         * short-term forecast without overcrowding the interface.
         */
        int numberOfForecasts =
                Math.min(5, list.size());

        for (int i = 0; i < numberOfForecasts; i++) {

            JsonObject item =
                    list.get(i).getAsJsonObject();

            JsonObject main =
                    item.getAsJsonObject("main");

            JsonObject wind =
                    item.getAsJsonObject("wind");

            JsonObject weather =
                    item.getAsJsonArray("weather")
                            .get(0)
                            .getAsJsonObject();

            long timestamp =
                    item.get("dt").getAsLong();

            /*
             * The API provides the city's timezone offset.
             * Adding the offset to UTC produces the local forecast time.
             */
            LocalDateTime localDateTime =
                    LocalDateTime.ofInstant(
                            Instant.ofEpochSecond(timestamp),
                            ZoneOffset.UTC)
                            .plusSeconds(
                                    weatherData.getTimezoneOffset());

            WeatherData.ForecastItem forecast =
                    new WeatherData.ForecastItem(
                            localDateTime,
                            main.get("temp").getAsDouble(),
                            main.get("humidity").getAsInt(),
                            wind.get("speed").getAsDouble(),
                            weather.get("main").getAsString(),
                            weather.get("description")
                                    .getAsString(),
                            weather.get("icon").getAsString()
                    );

            weatherData.addForecast(forecast);
        }
    }

    private void validateApiKey() throws IOException {

        if (API_KEY.equals("YOUR_OPENWEATHER_API_KEY")
                || API_KEY.isBlank()) {

            throw new IOException(
                    "Please add your OpenWeatherMap API key "
                            + "to WeatherService.java.");
        }
    }
}