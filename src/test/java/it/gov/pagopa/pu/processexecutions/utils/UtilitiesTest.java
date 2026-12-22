package it.gov.pagopa.pu.processexecutions.utils;

import it.gov.pagopa.pu.processexecutions.dto.LocalDateIntervalFilter;
import it.gov.pagopa.pu.processexecutions.dto.OffsetDateTimeIntervalFilter;
import it.gov.pagopa.pu.processexecutions.exception.InvalidTimeRangeException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.slf4j.MDC;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.temporal.ChronoUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class UtilitiesTest {

  public static void setTraceId(String traceId) {
    setTraceId(traceId, null);
  }
  public static void setTraceId(String traceId, String spanId) {
    MDC.put("traceId", traceId);
    MDC.put("spanId", spanId);
  }
  public static void clearTraceIdContext(){
    MDC.clear();
  }

  @Test
  void testGetTraceId(){
    // Given
    String expectedResult = "TRACEID";
    setTraceId(expectedResult);

    // When
    String result = Utilities.getTraceId();

    // Then
    Assertions.assertSame(expectedResult, result);
    clearTraceIdContext();
  }

  @Test
  void testGetSpanId(){
    // Given
    String expectedResult = "SPANID";
    setTraceId("TRACEID", expectedResult);

    // When
    String result = Utilities.getSpanId();

    // Then
    Assertions.assertSame(expectedResult, result);
    clearTraceIdContext();
  }

  @ParameterizedTest
  @MethodSource("valueSource")
  void testIsValidIntervalBetweenOffsetDateTime(OffsetDateTime dateFrom, OffsetDateTime dateTo, ChronoUnit chronoUnit, Long maxInterval, Boolean expectedResult){

    boolean result = Utilities.isValidIntervalBetweenOffsetDateTime(dateFrom, dateTo, "paymentDateTime", chronoUnit, maxInterval);

    assertEquals(expectedResult, result);
  }

  static Stream<Arguments> valueSource() {
    OffsetDateTime now = OffsetDateTime.now();
    return Stream.of(
      Arguments.of(now, now.plusMinutes(24), ChronoUnit.MINUTES, 24L, true),
      Arguments.of(now, now.plusHours(20), ChronoUnit.HOURS, 20L, true),
      Arguments.of(now, now.plusDays(60), ChronoUnit.DAYS, 60L, true),
      Arguments.of(now, now.plusWeeks(4), ChronoUnit.WEEKS, 4L, true),
      Arguments.of(now, now.plusMonths(5), ChronoUnit.MONTHS, 5L, true),
      Arguments.of(now, now.plusYears(3), ChronoUnit.YEARS,3L, true),
      Arguments.of(now, now.plusHours(20), ChronoUnit.HOURS, 10L, false),
      Arguments.of(now, now.plusDays(60), ChronoUnit.DAYS, 30L, false),
      Arguments.of(now, now.plusWeeks(4), ChronoUnit.WEEKS, 3L, false),
      Arguments.of(now, now.plusMonths(5), ChronoUnit.MONTHS, 2L, false),
      Arguments.of(now, now.plusYears(3), ChronoUnit.YEARS,2L, false)
    );
  }

  @ParameterizedTest
  @MethodSource("valueSourceLocalDate")
  void testIsValidIntervalBetweenLocalDate(LocalDate dateFrom, LocalDate dateTo, ChronoUnit chronoUnit, Long maxInterval, Boolean expectedResult){

    boolean result = Utilities.isValidIntervalBetweenLocalDate(dateFrom, dateTo,"paymentDateTime", chronoUnit, maxInterval);

    assertEquals(expectedResult, result);
  }

  static Stream<Arguments> valueSourceLocalDate() {
    LocalDate now = LocalDate.now();
    return Stream.of(
      Arguments.of(now, now.plusDays(60), ChronoUnit.DAYS, 60L, true),
      Arguments.of(now, now.plusWeeks(4), ChronoUnit.WEEKS, 4L, true),
      Arguments.of(now, now.plusMonths(5), ChronoUnit.MONTHS, 5L, true),
      Arguments.of(now, now.plusYears(3), ChronoUnit.YEARS,3L, true),
      Arguments.of(now, now.plusDays(60), ChronoUnit.DAYS, 30L, false),
      Arguments.of(now, now.plusWeeks(4), ChronoUnit.WEEKS, 3L, false),
      Arguments.of(now, now.plusMonths(5), ChronoUnit.MONTHS, 2L, false),
      Arguments.of(now, now.plusYears(3), ChronoUnit.YEARS,2L, false)
    );
  }

  @Test
  void givenBothDatesWhenValidateDateFiltersThenNoException() {
    LocalDate from = LocalDate.now().minusDays(10);
    LocalDate to = LocalDate.now();
    LocalDateIntervalFilter dateFilter = new LocalDateIntervalFilter(from, to);

    assertDoesNotThrow(() -> Utilities.validateDateFilters(dateFilter, "testDate"));
  }

  @Test
  void givenBothDatesNullWhenValidateDateFiltersThenNoException() {
    LocalDateIntervalFilter dateFilter = new LocalDateIntervalFilter(null, null);

    assertDoesNotThrow(() -> Utilities.validateDateFilters(dateFilter, "testDate"));
  }

  @Test
  void givenOnlyFromDateWhenValidateDateFiltersThenThrowException() {
    LocalDate from = LocalDate.now().minusDays(10);
    LocalDateIntervalFilter dateFilter = new LocalDateIntervalFilter(from, null);

    Exception exception = assertThrows(InvalidTimeRangeException.class, () -> Utilities.validateDateFilters(dateFilter, "testDate"));

    String expectedMessage = "Both testDateFrom and testDateTo must be set or both must be null";
    String actualMessage = exception.getMessage();

    assertTrue(actualMessage.contains(expectedMessage));
  }

  @Test
  void givenOnlyToDateWhenValidateDateFiltersThenThrowException() {
    LocalDate to = LocalDate.now();
    LocalDateIntervalFilter dateFilter = new LocalDateIntervalFilter(null, to);

    Exception exception = assertThrows(InvalidTimeRangeException.class, () -> Utilities.validateDateFilters(dateFilter, "testDate"));

    String expectedMessage = "Both testDateFrom and testDateTo must be set or both must be null";
    String actualMessage = exception.getMessage();

    assertTrue(actualMessage.contains(expectedMessage));
  }

  @Test
  void givenBothOffsetDateTimesWhenValidateDateFiltersThenNoException() {
    OffsetDateTime from = OffsetDateTime.now();
    OffsetDateTime to = OffsetDateTime.now().plusDays(1);
    OffsetDateTimeIntervalFilter dateFilter = new OffsetDateTimeIntervalFilter(from, to);

    assertDoesNotThrow(() -> Utilities.validateDateFilters(dateFilter, "testDate"));
  }

  @Test
  void givenBothOffsetDateTimesNullWhenValidateDateFiltersThenNoException() {
    OffsetDateTimeIntervalFilter dateFilter = new OffsetDateTimeIntervalFilter(null, null);

    assertDoesNotThrow(() -> Utilities.validateDateFilters(dateFilter, "testDate"));
  }

  @Test
  void givenOnlyFromOffsetDateTimeWhenValidateDateFiltersThenThrowException() {
    OffsetDateTime from = OffsetDateTime.now();
    OffsetDateTimeIntervalFilter dateFilter = new OffsetDateTimeIntervalFilter(from,null);

    Exception exception = assertThrows(InvalidTimeRangeException.class, () -> Utilities.validateDateFilters(dateFilter, "testDate"));

    String expectedMessage = "Both testDateFrom and testDateTo must be set or both must be null";
    String actualMessage = exception.getMessage();

    assertTrue(actualMessage.contains(expectedMessage));
  }

  @Test
  void givenOnlyToDateOffsetDateTimeWhenValidateDateFiltersThenThrowException() {
    OffsetDateTime to = OffsetDateTime.now();
    OffsetDateTimeIntervalFilter dateFilter = new OffsetDateTimeIntervalFilter(null,to);

    Exception exception = assertThrows(InvalidTimeRangeException.class, () -> Utilities.validateDateFilters(dateFilter, "testDate"));

    String expectedMessage = "Both testDateFrom and testDateTo must be set or both must be null";
    String actualMessage = exception.getMessage();

    assertTrue(actualMessage.contains(expectedMessage));
  }

  @Test
  void givenValidFilterConfiguredWhenIsDateFilterConfiguredThenReturnTrue() {
    OffsetDateTime from = OffsetDateTime.now();
    OffsetDateTime to = OffsetDateTime.now().plusDays(1);
    OffsetDateTimeIntervalFilter filter = new OffsetDateTimeIntervalFilter(from, to);

    boolean result = Utilities.isDateFilterConfigured(filter, "testFilter");

    assertTrue(result);
  }

  @Test
  void givenNullFilterConfiguredWhenIsDateFilterConfiguredThenReturnFalse() {
    boolean result = Utilities.isDateFilterConfigured(null, "testFilter");

    assertFalse(result);
  }

  @Test
  void givenFromAndToSetToNullConfiguredWhenIsDateFilterConfiguredThenReturnFalse() {
    OffsetDateTimeIntervalFilter filter = new OffsetDateTimeIntervalFilter(null, null);

    boolean result = Utilities.isDateFilterConfigured(filter, "testFilter");

    assertFalse(result);
  }

  @Test
  void givenOnlyFromSetToNullWhenIsDateFilterConfiguredThenThrowException() {
    OffsetDateTime to = OffsetDateTime.now();
    OffsetDateTimeIntervalFilter filter = new OffsetDateTimeIntervalFilter(null, to);

    Exception exception = assertThrows(InvalidTimeRangeException.class, () -> Utilities.isDateFilterConfigured(filter, "testFilter"));

    String expectedMessage = "Both testFilterFrom and testFilterTo must be set or both must be null";
    assertTrue(exception.getMessage().contains(expectedMessage));
  }

  @Test
  void givenOnlyToSetToNullWhenIsDateFilterConfiguredThenThrowException() {
    OffsetDateTime from = OffsetDateTime.now();
    OffsetDateTimeIntervalFilter filter = new OffsetDateTimeIntervalFilter(from, null);

    Exception exception = assertThrows(InvalidTimeRangeException.class, () -> Utilities.isDateFilterConfigured(filter, "testFilter"));

    String expectedMessage = "Both testFilterFrom and testFilterTo must be set or both must be null";
    assertTrue(exception.getMessage().contains(expectedMessage));
  }

  @Test
  void givenFromAfterToWhenValidateLocalDateFiltersThenThrowException() {
    LocalDate from = LocalDate.now();
    LocalDate to = from.minusDays(1);
    LocalDateIntervalFilter dateFilter = new LocalDateIntervalFilter(from, to);

    Exception exception = assertThrows(InvalidTimeRangeException.class, () -> Utilities.validateDateFilters(dateFilter, "testDate"));

    assertTrue(exception.getMessage().contains("testDateTo must be after testDateFrom"));
  }

  @Test
  void givenFromAfterToWhenValidateOffsetDateTimeFiltersThenThrowException() {
    OffsetDateTime from = OffsetDateTime.now();
    OffsetDateTime to = from.minusDays(1);
    OffsetDateTimeIntervalFilter dateFilter = new OffsetDateTimeIntervalFilter(from, to);

    Exception exception = assertThrows(InvalidTimeRangeException.class, () -> Utilities.validateDateFilters(dateFilter, "testDate"));

    assertTrue(exception.getMessage().contains("testDateTo must be after testDateFrom"));
  }

  @Test
  void givenFromAfterToWhenIsDateFilterConfiguredThenThrowException() {
    OffsetDateTime from = OffsetDateTime.now();
    OffsetDateTime to = from.minusDays(1);
    OffsetDateTimeIntervalFilter filter = new OffsetDateTimeIntervalFilter(from, to);

    Exception exception = assertThrows(InvalidTimeRangeException.class, () -> Utilities.isDateFilterConfigured(filter, "testFilter"));

    assertTrue(exception.getMessage().contains("testFilterTo must be after testFilterFrom"));
  }

  @Test
  void givenFromEqualToToWhenValidateLocalDateFiltersThenNoException() {
    LocalDate date = LocalDate.now();
    LocalDateIntervalFilter dateFilter = new LocalDateIntervalFilter(date, date);

    assertDoesNotThrow(() -> Utilities.validateDateFilters(dateFilter, "testDate"));
  }

  @Test
  void givenFromEqualToToWhenValidateOffsetDateTimeFiltersThenNoException() {
    OffsetDateTime date = OffsetDateTime.now();
    OffsetDateTimeIntervalFilter dateFilter = new OffsetDateTimeIntervalFilter(date, date);

    assertDoesNotThrow(() -> Utilities.validateDateFilters(dateFilter, "testDate"));
  }
}
