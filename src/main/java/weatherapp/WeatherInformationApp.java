package weatherapp;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Weather Information App
 *
 * A Java Swing application that retrieves real-time weather
 * information from OpenWeatherMap and presents it through
 * a graphical interface.
 */
public class WeatherInformationApp extends JFrame {

    private final WeatherService weatherService;

    private final JTextField cityField;
    private final JButton searchButton;
    private final JButton historyButton;

    private final JComboBox<String> temperatureUnitBox;
    private final JComboBox<String> windUnitBox;

    private final JLabel locationLabel;
    private final JLabel temperatureLabel;
    private final JLabel conditionLabel;
    private final JLabel humidityLabel;
    private final JLabel windLabel;
    private final JLabel feelsLikeLabel;
    private final JLabel weatherIconLabel;
    private final JLabel statusLabel;

    private final JPanel mainPanel;
    private final JPanel forecastPanel;

    private WeatherData currentWeather;

    private final List<WeatherData.SearchHistory> searchHistory;

    public WeatherInformationApp() {

        weatherService = new WeatherService();
        searchHistory = new ArrayList<>();

        setTitle("Weather Information App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 720);
        setLocationRelativeTo(null);

        mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));

        setContentPane(mainPanel);

        cityField = new JTextField();
        searchButton = new JButton("Search");
        historyButton = new JButton("History");

        temperatureUnitBox =
                new JComboBox<>(
                        new String[]{"Celsius (°C)", "Fahrenheit (°F)"});

        windUnitBox =
                new JComboBox<>(
                        new String[]{"km/h", "mph"});

        locationLabel = new JLabel("Enter a city to begin");
        temperatureLabel = new JLabel("--°");
        conditionLabel = new JLabel("Weather condition");
        humidityLabel = new JLabel("Humidity: --");
        windLabel = new JLabel("Wind: --");
        feelsLikeLabel = new JLabel("Feels like: --");
        weatherIconLabel = new JLabel("☁");
        statusLabel = new JLabel("Ready");

        forecastPanel =
                new JPanel(
                        new GridLayout(1, 5, 10, 10));

        buildInterface();
        attachEvents();

        updateBackground();

        setVisible(true);
    }

    /**
     * Builds the graphical interface.
     */
    private void buildInterface() {

        mainPanel.setBackground(new Color(235, 242, 248));

        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setOpaque(false);

        JLabel title =
                new JLabel("Weather Information App");

        title.setFont(
                new Font("SansSerif", Font.BOLD, 28));

        JPanel searchPanel =
                new JPanel(new BorderLayout(8, 8));

        searchPanel.setOpaque(false);

        cityField.setFont(
                new Font("SansSerif", Font.PLAIN, 16));

        cityField.setToolTipText(
                "Enter a city name, for example: Sylhet");

        searchPanel.add(
                cityField,
                BorderLayout.CENTER);

        searchPanel.add(
                searchButton,
                BorderLayout.EAST);

        JPanel unitPanel =
                new JPanel(new FlowLayout(FlowLayout.RIGHT));

        unitPanel.setOpaque(false);

        unitPanel.add(
                new JLabel("Temperature:"));

        unitPanel.add(
                temperatureUnitBox);

        unitPanel.add(
                new JLabel("Wind:"));

        unitPanel.add(
                windUnitBox);

        unitPanel.add(
                historyButton);

        header.add(title, BorderLayout.NORTH);
        header.add(searchPanel, BorderLayout.CENTER);
        header.add(unitPanel, BorderLayout.SOUTH);

        mainPanel.add(
                header,
                BorderLayout.NORTH);

        JPanel currentPanel =
                new JPanel(new BorderLayout(15, 15));

        currentPanel.setOpaque(false);

        JPanel summaryPanel =
                new JPanel(new BorderLayout());

        summaryPanel.setOpaque(false);

        locationLabel.setFont(
                new Font("SansSerif", Font.BOLD, 24));

        temperatureLabel.setFont(
                new Font("SansSerif", Font.BOLD, 58));

        conditionLabel.setFont(
                new Font("SansSerif", Font.PLAIN, 18));

        weatherIconLabel.setFont(
                new Font("Segoe UI Emoji", Font.PLAIN, 65));

        summaryPanel.add(
                locationLabel,
                BorderLayout.NORTH);

        summaryPanel.add(
                temperatureLabel,
                BorderLayout.CENTER);

        JPanel descriptionPanel =
                new JPanel(new FlowLayout(FlowLayout.LEFT));

        descriptionPanel.setOpaque(false);

        descriptionPanel.add(weatherIconLabel);
        descriptionPanel.add(conditionLabel);

        summaryPanel.add(
                descriptionPanel,
                BorderLayout.SOUTH);

        JPanel detailsPanel =
                new JPanel(
                        new GridLayout(3, 1, 5, 5));

        detailsPanel.setOpaque(false);

        styleDetailLabel(humidityLabel);
        styleDetailLabel(windLabel);
        styleDetailLabel(feelsLikeLabel);

        detailsPanel.add(humidityLabel);
        detailsPanel.add(windLabel);
        detailsPanel.add(feelsLikeLabel);

        currentPanel.add(
                summaryPanel,
                BorderLayout.CENTER);

        currentPanel.add(
                detailsPanel,
                BorderLayout.EAST);

        JPanel forecastContainer =
                new JPanel(new BorderLayout(5, 5));

        forecastContainer.setOpaque(false);

        JLabel forecastTitle =
                new JLabel("Short-Term Forecast");

        forecastTitle.setFont(
                new Font("SansSerif", Font.BOLD, 20));

        forecastContainer.add(
                forecastTitle,
                BorderLayout.NORTH);

        forecastPanel.setOpaque(false);

        forecastContainer.add(
                forecastPanel,
                BorderLayout.CENTER);

        JPanel centre =
                new JPanel(new BorderLayout(10, 10));

        centre.setOpaque(false);

        centre.add(
                currentPanel,
                BorderLayout.NORTH);

        centre.add(
                forecastContainer,
                BorderLayout.CENTER);

        mainPanel.add(
                centre,
                BorderLayout.CENTER);

        statusLabel.setFont(
                new Font("SansSerif", Font.ITALIC, 12));

        mainPanel.add(
                statusLabel,
                BorderLayout.SOUTH);
    }

    /**
     * Applies common styling to detail labels.
     */
    private void styleDetailLabel(JLabel label) {

        label.setFont(
                new Font("SansSerif", Font.PLAIN, 17));

        label.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(190, 200, 210)),
                        new EmptyBorder(
                                10, 15, 10, 15)));
    }

    /**
     * Registers button and selection events.
     */
    private void attachEvents() {

        searchButton.addActionListener(
                this::performSearch);

        cityField.addActionListener(
                this::performSearch);

        historyButton.addActionListener(
                event -> showHistory());

        temperatureUnitBox.addActionListener(
                event -> refreshDisplayedUnits());

        windUnitBox.addActionListener(
                event -> refreshDisplayedUnits());
    }

    /**
     * Starts an asynchronous weather search.
     */
    private void performSearch(ActionEvent event) {

        String city =
                cityField.getText().trim();

        if (city.isEmpty()) {

            showError(
                    "Please enter a city name before searching.");

            return;
        }

        searchButton.setEnabled(false);

        statusLabel.setText(
                "Retrieving weather information...");

        SwingWorker<WeatherData, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected WeatherData doInBackground()
                            throws Exception {

                        return weatherService
                                .getWeather(city);
                    }

                    @Override
                    protected void done() {

                        try {

                            currentWeather = get();

                            searchHistory.add(
                                    new WeatherData.SearchHistory(
                                            currentWeather
                                                    .getCityName()));

                            displayWeather();

                            statusLabel.setText(
                                    "Weather updated successfully.");

                        } catch (Exception exception) {

                            Throwable cause =
                                    exception.getCause();

                            if (cause == null) {
                                cause = exception;
                            }

                            showError(
                                    cause.getMessage());
                        }

                        searchButton.setEnabled(true);
                    }
                };

        worker.execute();
    }

    /**
     * Displays the retrieved weather information.
     */
    private void displayWeather() {

        locationLabel.setText(
                currentWeather.getCityName()
                        + ", "
                        + currentWeather.getCountry());

        conditionLabel.setText(
                capitalise(
                        currentWeather.getDescription()));

        weatherIconLabel.setText(
                getWeatherEmoji(
                        currentWeather.getIconCode()));

        humidityLabel.setText(
                "Humidity: "
                        + currentWeather.getHumidity()
                        + "%");

        refreshDisplayedUnits();

        updateForecast();

        updateBackground();
    }

    /**
     * Updates temperature and wind units.
     */
    private void refreshDisplayedUnits() {

        if (currentWeather == null) {
            return;
        }

        boolean fahrenheit =
                temperatureUnitBox
                        .getSelectedIndex() == 1;

        boolean miles =
                windUnitBox
                        .getSelectedIndex() == 1;

        double temperature =
                fahrenheit
                        ? currentWeather
                            .getTemperatureFahrenheit()
                        : currentWeather
                            .getTemperatureCelsius();

        double feelsLike =
                fahrenheit
                        ? (currentWeather
                            .getFeelsLikeCelsius() * 9 / 5) + 32
                        : currentWeather
                            .getFeelsLikeCelsius();

        double wind =
                miles
                        ? currentWeather
                            .getWindSpeedMph()
                        : currentWeather
                            .getWindSpeedKmh();

        temperatureLabel.setText(
                String.format(
                        "%.1f°%s",
                        temperature,
                        fahrenheit ? "F" : "C"));

        feelsLikeLabel.setText(
                String.format(
                        "Feels like: %.1f°%s",
                        feelsLike,
                        fahrenheit ? "F" : "C"));

        windLabel.setText(
                String.format(
                        "Wind: %.1f %s",
                        wind,
                        miles ? "mph" : "km/h"));

        updateForecast();
    }

    /**
     * Displays the five forecast cards.
     */
    private void updateForecast() {

        if (currentWeather == null) {
            return;
        }

        forecastPanel.removeAll();

        boolean fahrenheit =
                temperatureUnitBox
                        .getSelectedIndex() == 1;

        boolean miles =
                windUnitBox
                        .getSelectedIndex() == 1;

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "EEE, HH:mm");

        for (WeatherData.ForecastItem forecast
                : currentWeather.getForecasts()) {

            JPanel card =
                    new JPanel(
                            new BorderLayout(5, 5));

            card.setBorder(
                    BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(
                                    new Color(190, 200, 210)),
                            new EmptyBorder(
                                    10, 8, 10, 8)));

            JLabel time =
                    new JLabel(
                            forecast.getDateTime()
                                    .format(formatter),
                            SwingConstants.CENTER);

            time.setFont(
                    new Font(
                            "SansSerif",
                            Font.BOLD,
                            14));

            JLabel icon =
                    new JLabel(
                            getWeatherEmoji(
                                    forecast.getIconCode()),
                            SwingConstants.CENTER);

            icon.setFont(
                    new Font(
                            "Segoe UI Emoji",
                            Font.PLAIN,
                            35));

            double temperature =
                    fahrenheit
                            ? forecast
                                .getTemperatureFahrenheit()
                            : forecast
                                .getTemperatureCelsius();

            double wind =
                    miles
                            ? forecast.getWindSpeedMph()
                            : forecast.getWindSpeedKmh();

            JLabel information =
                    new JLabel(
                            "<html><center>"
                                    + String.format(
                                    "%.1f°%s",
                                    temperature,
                                    fahrenheit
                                            ? "F"
                                            : "C")
                                    + "<br>"
                                    + capitalise(
                                    forecast.getDescription())
                                    + "<br>"
                                    + "Humidity: "
                                    + forecast.getHumidity()
                                    + "%<br>"
                                    + String.format(
                                    "Wind: %.1f %s",
                                    wind,
                                    miles
                                            ? "mph"
                                            : "km/h")
                                    + "</center></html>",
                            SwingConstants.CENTER);

            card.add(time, BorderLayout.NORTH);
            card.add(icon, BorderLayout.CENTER);
            card.add(information, BorderLayout.SOUTH);

            forecastPanel.add(card);
        }

        forecastPanel.revalidate();
        forecastPanel.repaint();
    }

    /**
     * Displays previous searches and timestamps.
     */
    private void showHistory() {

        if (searchHistory.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "No searches have been recorded yet.",
                    "Search History",
                    JOptionPane.INFORMATION_MESSAGE);

            return;
        }

        DefaultListModel<String> model =
                new DefaultListModel<>();

        for (int i = searchHistory.size() - 1;
             i >= 0;
             i--) {

            model.addElement(
                    searchHistory.get(i).toString());
        }

        JList<String> historyList =
                new JList<>(model);

        JScrollPane scrollPane =
                new JScrollPane(historyList);

        scrollPane.setPreferredSize(
                new Dimension(500, 250));

        JOptionPane.showMessageDialog(
                this,
                scrollPane,
                "Recent Weather Searches",
                JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Changes the application background according
     * to the approximate time of day.
     */
    private void updateBackground() {

        int hour = LocalTime.now().getHour();

        Color background;

        if (hour >= 6 && hour < 12) {

            // Morning
            background =
                    new Color(225, 239, 248);

        } else if (hour >= 12 && hour < 17) {

            // Afternoon
            background =
                    new Color(238, 243, 235);

        } else if (hour >= 17 && hour < 20) {

            // Evening
            background =
                    new Color(248, 226, 204);

        } else {

            // Night
            background =
                    new Color(215, 220, 235);
        }

        mainPanel.setBackground(background);
    }

    /**
     * Converts weather codes into simple visual symbols.
     */
    private String getWeatherEmoji(String iconCode) {

        if (iconCode == null) {
            return "☁";
        }

        if (iconCode.startsWith("01")) {
            return iconCode.endsWith("n") ? "🌙" : "☀";
        }

        if (iconCode.startsWith("02")) {
            return "🌤";
        }

        if (iconCode.startsWith("03")
                || iconCode.startsWith("04")) {
            return "☁";
        }

        if (iconCode.startsWith("09")
                || iconCode.startsWith("10")) {
            return "🌧";
        }

        if (iconCode.startsWith("11")) {
            return "⛈";
        }

        if (iconCode.startsWith("13")) {
            return "❄";
        }

        if (iconCode.startsWith("50")) {
            return "🌫";
        }

        return "☁";
    }

    /**
     * Capitalises the first character of a string.
     */
    private String capitalise(String text) {

        if (text == null || text.isEmpty()) {
            return "";
        }

        return text.substring(0, 1).toUpperCase()
                + text.substring(1);
    }

    /**
     * Shows an error message without terminating the application.
     */
    private void showError(String message) {

        if (message == null || message.isBlank()) {
            message =
                    "An unexpected error occurred.";
        }

        statusLabel.setText(
                "Unable to retrieve weather information.");

        JOptionPane.showMessageDialog(
                this,
                message,
                "Weather Service Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                WeatherInformationApp::new);
    }
}