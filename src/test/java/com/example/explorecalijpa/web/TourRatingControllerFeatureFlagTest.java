package com.example.explorecalijpa.web;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.core.Is.is;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.example.explorecalijpa.business.TourRatingService;

/**
 * Tests that verify the tour rating API can be disabled via feature flags.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "features.tour-ratings=false")
public class TourRatingControllerFeatureFlagTest {

    private static final int TOUR_ID = 999;
    private static final String TOUR_RATINGS_URL = "/tours/" + TOUR_ID + "/ratings";

    @Autowired
    private TestRestTemplate restTemplate;

    @MockBean
    private TourRatingService serviceMock;

    private TestRestTemplate userRestTemplate;
    private TestRestTemplate adminRestTemplate;

    @BeforeEach
    void setUp() {
        this.userRestTemplate = restTemplate.withBasicAuth("user", "password");
        this.adminRestTemplate = restTemplate.withBasicAuth("admin", "admin123");
    }

    @Test
    void ratingsDisabledReturnsNotFound() {
        ResponseEntity<String> res = userRestTemplate.getForEntity(TOUR_RATINGS_URL, String.class);
        assertThat(res.getStatusCode(), is(HttpStatus.NOT_FOUND));
    }
    @Test
    void ratingsDisabledReturnsNotFoundForAverage() {
        String url = TOUR_RATINGS_URL + "/average";
        ResponseEntity<String> res = userRestTemplate.getForEntity(url, String.class);
        assertThat(res.getStatusCode(), is(HttpStatus.NOT_FOUND));
    }

    @Test
    void ratingsDisabledReturnsNotFoundForCreate() {
        RatingDto dto = new RatingDto(5, "test", 1000);
        ResponseEntity<String> res = adminRestTemplate.postForEntity(TOUR_RATINGS_URL, dto, String.class);
        assertThat(res.getStatusCode(), is(HttpStatus.NOT_FOUND));
    }

    @Test
    void ratingsDisabledReturnsNotFoundForPut() {
        RatingDto dto = new RatingDto(5, "test", 1000);
        ResponseEntity<String> res = adminRestTemplate.exchange(
                TOUR_RATINGS_URL, org.springframework.http.HttpMethod.PUT, new org.springframework.http.HttpEntity<>(dto), String.class);
        assertThat(res.getStatusCode(), is(HttpStatus.NOT_FOUND));
    }

    @Test
    void ratingsDisabledReturnsNotFoundForPatch() {
        RatingDto dto = new RatingDto(5, "test", 1000);
        ResponseEntity<String> res = adminRestTemplate.exchange(
                TOUR_RATINGS_URL, org.springframework.http.HttpMethod.PATCH, new org.springframework.http.HttpEntity<>(dto), String.class);
        assertThat(res.getStatusCode(), is(HttpStatus.NOT_FOUND));
    }

    @Test
    void ratingsDisabledReturnsNotFoundForDelete() {
        String url = TOUR_RATINGS_URL + "/1000";
        ResponseEntity<String> res = adminRestTemplate.exchange(
                url, org.springframework.http.HttpMethod.DELETE, null, String.class);
        assertThat(res.getStatusCode(), is(HttpStatus.NOT_FOUND));
    }

    @Test
    void ratingsDisabledReturnsNotFoundForBatch() {
        String url = TOUR_RATINGS_URL + "/batch?score=5";
        java.util.List<Integer> customers = java.util.List.of(1000, 1001);
        ResponseEntity<String> res = adminRestTemplate.postForEntity(url, customers, String.class);
        assertThat(res.getStatusCode(), is(HttpStatus.NOT_FOUND));
    }
}
