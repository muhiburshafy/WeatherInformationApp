package weatherapp;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores the weather information returned by the API.
 *
 * The class keeps the API response separate from the graphical
 * user interface. This makes the application easier to maintain
 * and allows the same weather data to be displayed in different ways.
 */
public class WeatherData {

    private String cityName;
    private String country;
    private double temperatureCelsius;
    private double feelsLikeCelsius;
    private int humidity;
    private double windSpeedMetersPerSecond;
    private String condition;
    private String description;
    private String iconCode;

    private long sunrise;
    private long sunset;
    private int timezoneOffset;

    private List<ForecastItem> forecasts;

    public WeatherData() {
        forecasts = new ArrayList<>();
    }

    public String getCityName() {
        return cityName;
    }

    public void setCityName(String cityName) {
        this.cityName = cityName;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public double getTemperatureCelsius() {
        return temperatureCelsius;
    }

    public void setTemperatureCelsius(double temperatureCelsius) {
        this.temperatureCelsius = temperatureCelsius;
    }

    public double getFeelsLikeCelsius() {
        return feelsLikeCelsius;
    }

    public void setFeelsLikeCelsius(double feelsLikeCelsius) {
        this.feelsLikeCelsius = feelsLikeCelsius;
    }

    public int getHumidity() {
        return humidity;
    }

    public void setHumidity(int humidity) {
        this.humidity = humidity;
    }

    public double getWindSpeedMetersPerSecond() {
        return windSpeedMetersPerSecond;
    }

    public void setWindSpeedMetersPerSecond(double windSpeedMetersPerSecond) {
        this.windSpeedMetersPerSecond = windSpeedMetersPerSecond;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getIconCode() {
        return iconCode;
    }

    public void setIconCode(String iconCode) {
        this.iconCode = iconCode;
    }

    public long getSunrise() {
        return sunrise;
    }

    public void setSunrise(long sunrise) {
        this.sunrise = sunrise;
    }

    public long getSunset() {
        return sunset;
    }

    public void setSunset(long sunset) {
        this.sunset = sunset;
    }

    public int getTimezoneOffset() {
        return timezoneOffset;
    }

    public void setTimezoneOffset(int timezoneOffset) {
        this.timezoneOffset = timezoneOffset;
    }

    public List<ForecastItem> getForecasts() {
        return forecasts;
    }

    public void addForecast(ForecastItem forecast) {
        forecasts.add(forecast);
    }

    /**
     * Converts Celsius to Fahrenheit.
     */
    public double getTemperatureFahrenheit() {
        return (temperatureCelsius * 9 / 5) + 32;
    }

    /**
     * Converts meters per second to kilometres per hour.
     */
    public double getWindSpeedKmh() {
        return windSpeedMetersPerSecond * 3.6;
    }

    /**
     * Converts meters per second to miles per hour.
     */
    public double getWindSpeedMph() {
        return windSpeedMetersPerSecond * 2.23694;
    }

    /**
     * Represents one forecast entry.
     */
    public static class ForecastItem {

        private LocalDateTime dateTime;
        private double temperatureCelsius;
        private int humidity;
        private double windSpeedMetersPerSecond;
        private String condition;
        private String description;
        private String iconCode;

        public ForecastItem(
                LocalDateTime dateTime,
                double temperatureCelsius,
                int humidity,
                double windSpeedMetersPerSecond,
                String condition,
                String description,
                String iconCode) {

            this.dateTime = dateTime;
            this.temperatureCelsius = temperatureCelsius;
            this.humidity = humidity;
            this.windSpeedMetersPerSecond = windSpeedMetersPerSecond;
            this.condition = condition;
            this.description = description;
            this.iconCode = iconCode;
        }

        public LocalDateTime getDateTime() {
            return dateTime;
        }

        public double getTemperatureCelsius() {
            return temperatureCelsius;
        }

        public double getTemperatureFahrenheit() {
            return (temperatureCelsius * 9 / 5) + 32;
        }

        public int getHumidity() {
            return humidity;
        }

        public double getWindSpeedKmh() {
            return windSpeedMetersPerSecond * 3.6;
        }

        public double getWindSpeedMph() {
            return windSpeedMetersPerSecond * 2.23694;
        }

        public String getCondition() {
            return condition;
        }

        public String getDescription() {
            return description;
        }

        public String getIconCode() {
            return iconCode;
        }
    }

    /**
     * Represents one item in the search history.
     */
    public static class SearchHistory {

        private final String city;
        private final LocalDateTime timestamp;

        public SearchHistory(String city) {
            this.city = city;
            this.timestamp = LocalDateTime.now();
        }

        public String getCity() {
            return city;
        }

        public String getTimestamp() {
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

            return timestamp.format(formatter);
        }

        @Override
        public String toString() {
            return city + " — " + getTimestamp();
        }
    }
}