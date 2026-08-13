# Weather Information App

## 1. Project Overview

The Weather Information App is a Java desktop application designed to provide users with current and short-term weather information for a selected city. The application combines a graphical user interface with an online weather service so that information can be retrieved without requiring the user to work with the API directly.

The application was developed using Java Swing. It accepts a city name, converts that name into geographic coordinates, retrieves weather information, and presents the results in an organised graphical interface.

The project demonstrates event-driven programming, object-oriented design, API communication, JSON processing, input validation, unit conversion, exception handling, and GUI development.

## 2. Main Features

The application provides the following features:

* Search weather information by city name.
* Retrieve real-time weather information from OpenWeatherMap.
* Display the current temperature.
* Display the apparent or "feels like" temperature.
* Display humidity.
* Display wind speed.
* Display the current weather condition.
* Represent weather conditions with visual icons.
* Display five short-term forecast entries.
* Switch temperature between Celsius and Fahrenheit.
* Switch wind speed between kilometres per hour and miles per hour.
* Maintain a history of recent searches.
* Attach timestamps to weather searches.
* Change the application's background according to the time of day.
* Handle invalid searches and API failures without terminating the application.
* Perform network requests in the background so that the GUI remains responsive.

## 3. Technologies Used

The project uses:

* Java 17
* Java Swing
* Java HTTP Client
* Gson
* OpenWeatherMap API
* Maven

Java's `HttpClient` class is responsible for sending HTTP requests and receiving the API responses. This avoids the need for a separate HTTP networking framework.

OpenWeatherMap provides the current weather endpoint, geocoding endpoint, and short-term forecast endpoint used by the application.

## 4. API Configuration

The application requires an OpenWeatherMap API key.

Open the file:

`WeatherService.java`

Find:

`YOUR_OPENWEATHER_API_KEY`

Replace it with the API key associated with the OpenWeatherMap account.

For example:

`private static final String API_KEY = "YOUR_ACTUAL_KEY";`

The API key should not be shared publicly or uploaded to a public GitHub repository.

## 5. How the Application Works

When the user enters a city and presses the Search button, the application first validates the input.

The city name is then sent to the OpenWeatherMap Geocoding API. The returned latitude and longitude are used to request the current weather and forecast information.

The returned JSON data is parsed using Gson. The relevant values are placed into Java objects and then displayed through the Swing interface.

The network operation is performed using `SwingWorker`. This prevents the graphical interface from becoming unresponsive while the application is waiting for the remote API to respond.

## 6. Unit Conversion

The weather API returns temperature in Celsius and wind speed in metres per second because the application requests metric measurements.

The application performs the following conversions locally:

### Celsius to Fahrenheit

`F = (C × 9 / 5) + 32`

### Metres per second to kilometres per hour

`km/h = m/s × 3.6`

### Metres per second to miles per hour

`mph = m/s × 2.23694`

This approach allows the user to change units without sending another weather request.

## 7. Search History

Every successful weather search is stored in an in-memory history list.

Each record contains:

* City name
* Date
* Time

The History button displays the most recent searches first.

The history is intentionally kept in memory rather than a database because persistent storage is not required for this assignment.

## 8. Dynamic Background

The application changes its background according to the current local time.

The interface uses separate visual states for:

* Morning
* Afternoon
* Evening
* Night

This feature gives the interface a more responsive appearance and demonstrates how application presentation can react to environmental conditions.

## 9. Error Handling

Several possible errors are handled by the program.

Examples include:

* Empty city input
* Unknown city
* Invalid API key
* API server failure
* Network failure
* Unexpected API response
* Interrupted network operation

Instead of terminating the application, the program displays an error message and allows the user to perform another search.

## 10. Running the Application

### Requirements

Install:

1. JDK 17 or later
2. Apache Maven
3. A valid OpenWeatherMap API key

### Steps

1. Open the project directory in an IDE such as IntelliJ IDEA, Eclipse, or NetBeans.
2. Open `WeatherService.java`.
3. Insert the OpenWeatherMap API key.
4. Allow Maven to download the Gson dependency.
5. Build the project.
6. Run `WeatherInformationApp.java`.
7. Enter a city name.
8. Press Search.

Example cities that can be tested include:

* Sylhet
* Dhaka
* London
* Tokyo
* New York
* Singapore

## 11. Project Structure

```text
WeatherInformationApp/
│
├── pom.xml
├── README.md
│
└── src/
    └── main/
        └── java/
            └── weatherapp/
                ├── WeatherInformationApp.java
                ├── WeatherService.java
                └── WeatherData.java
```

## 12. Design Approach

The program separates responsibilities into three classes.

`WeatherInformationApp` manages the graphical interface and user interaction.

`WeatherService` communicates with the weather API and processes the retrieved JSON data.

`WeatherData` represents weather information and provides unit-conversion methods.

This separation makes the program easier to understand, test, and modify.

## 13. Academic Purpose

The application demonstrates concepts associated with GUI programming and event-driven programming. Instead of executing only as a sequence of statements from beginning to end, the application waits for events such as button clicks, text input, and unit-selection changes.

The structure also reflects object-oriented programming because the interface, weather information, forecast entries, search-history records, and service responsible for API communication are represented through separate classes and objects.

## 14. Limitations

The current version stores search history only while the application is running. Closing the application removes the history.

The forecast section intentionally displays five upcoming forecast periods rather than the complete five-day dataset returned by the API. This keeps the interface compact and readable.

The application also requires an internet connection because the weather information is retrieved from an online service.

## 15. Conclusion

The Weather Information App combines several programming concepts into a single practical application. It demonstrates how Java can communicate with an external API, process JSON data, perform calculations, respond to GUI events, and present information through a user-friendly interface.

The project also demonstrates the importance of separating data processing from interface code. This makes the application easier to maintain while providing a clear example of event-driven GUI programming in Java.
