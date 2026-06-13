package com.example.weather.client;

import com.example.weather.exception.WeatherApiException;
import com.fasterxml.jackson.databind.JsonNode;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class OpenWeatherClient {

    private final RestClient restClient;
    private final String apiKey;

    public OpenWeatherClient(
            RestClient.Builder builder,
            @Value("${weather.api.base-url}") String baseUrl,
            @Value("${weather.api.key}") String apiKey
    ) {
        this.restClient = builder.baseUrl(baseUrl).build();
        this.apiKey = apiKey;
    }

    public CurrentWeatherData fetchCurrentWeather(String city) {
        ensureApiKey();

        try {
            JsonNode json = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/data/2.5/weather")
                            .queryParam("q", city)
                            .queryParam("appid", apiKey)
                            .queryParam("units", "metric")
                            .build())
                    .retrieve()
                    .body(JsonNode.class);

            if (json == null) {
                throw new WeatherApiException("Weather provider returned an empty response");
            }

            CurrentWeatherData data = new CurrentWeatherData();
            data.setCity(json.path("name").asText(city));
            data.setCountry(json.path("sys").path("country").asText(""));
            data.setLatitude(json.path("coord").path("lat").asDouble());
            data.setLongitude(json.path("coord").path("lon").asDouble());
            data.setTemperature(json.path("main").path("temp").asDouble());
            data.setHumidity(json.path("main").path("humidity").asInt());
            data.setPressure(json.path("main").path("pressure").asInt());
            data.setWindSpeed(json.path("wind").path("speed").asDouble());
            data.setCondition(firstWeatherCondition(json));
            return data;
        } catch (RestClientException ex) {
            throw new WeatherApiException("Unable to fetch current weather for " + city, ex);
        }
    }

    public List<ForecastWeatherData> fetchForecast(String city) {
        ensureApiKey();

        try {
            JsonNode json = restClient.get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/data/2.5/forecast")
                            .queryParam("q", city)
                            .queryParam("appid", apiKey)
                            .queryParam("units", "metric")
                            .build())
                    .retrieve()
                    .body(JsonNode.class);

            if (json == null) {
                throw new WeatherApiException("Weather provider returned an empty forecast response");
            }

            String responseCity = json.path("city").path("name").asText(city);
            String country = json.path("city").path("country").asText("");
            List<ForecastWeatherData> forecast = new ArrayList<>();

            for (JsonNode item : json.path("list")) {
                ForecastWeatherData data = new ForecastWeatherData();
                data.setCity(responseCity);
                data.setCountry(country);
                data.setForecastTime(toUtcDateTime(item.path("dt").asLong()));
                data.setTemperature(item.path("main").path("temp").asDouble());
                data.setHumidity(item.path("main").path("humidity").asInt());
                data.setWindSpeed(item.path("wind").path("speed").asDouble());
                data.setCondition(firstWeatherCondition(item));
                forecast.add(data);
            }

            return forecast;
        } catch (RestClientException ex) {
            throw new WeatherApiException("Unable to fetch forecast for " + city, ex);
        }
    }

    private void ensureApiKey() {
        if (!StringUtils.hasText(apiKey)) {
            throw new WeatherApiException("Missing WEATHER_API_KEY environment variable");
        }
    }

    private String firstWeatherCondition(JsonNode json) {
        JsonNode weather = json.path("weather");
        if (weather.isArray() && !weather.isEmpty()) {
            return weather.get(0).path("main").asText("Unknown");
        }
        return "Unknown";
    }

    private LocalDateTime toUtcDateTime(long epochSeconds) {
        return LocalDateTime.ofInstant(Instant.ofEpochSecond(epochSeconds), ZoneOffset.UTC);
    }
}
