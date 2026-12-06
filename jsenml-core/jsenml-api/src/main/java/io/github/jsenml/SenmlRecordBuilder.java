/*
 * Copyright 2026-present the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.github.jsenml;

import java.io.Serial;
import java.io.Serializable;
import java.util.Base64;
import org.jspecify.annotations.Nullable;

/**
 * Mutable builder of {@link SenmlRecord} instances. Not thread-safe.
 *
 * <p>Numeric fields and extensions accept any {@link Number}, converted to {@code double}: {@link
 * Float} through its decimal representation (e.g. {@code 23.1f} becomes {@code 23.1}), other types
 * with {@link Number#doubleValue()}, so e.g. {@code long} values beyond &plusmn;2<sup>53</sup> or
 * {@link java.math.BigDecimal} values may lose precision.
 */
public final class SenmlRecordBuilder implements Serializable {

  @Serial //
  private static final long serialVersionUID = 1L;

  @Nullable String baseName;
  @Nullable Double baseTime;
  @Nullable String baseUnit;
  @Nullable Double baseValue;
  @Nullable Double baseSum;
  @Nullable Integer baseVersion;
  @Nullable String name;
  @Nullable String unit;
  @Nullable Double value;
  @Nullable String stringValue;
  @Nullable Boolean booleanValue;
  byte @Nullable [] dataValue;
  @Nullable Double sum;
  @Nullable Double time;
  @Nullable Double updateTime;
  SenmlExtensionsBuilder extensions = SenmlExtensions.builder();

  SenmlRecordBuilder() {}

  SenmlRecordBuilder(SenmlRecord record) {
    this.baseName = record.getBaseName();
    this.baseTime = record.getBaseTime();
    this.baseUnit = record.getBaseUnit();
    this.baseValue = record.getBaseValue();
    this.baseSum = record.getBaseSum();
    this.baseVersion = record.getBaseVersion();
    this.name = record.getName();
    this.unit = record.getUnit();
    this.value = record.getValue();
    this.stringValue = record.getStringValue();
    this.booleanValue = record.getBooleanValue();
    this.dataValue = record.getDataValue();
    this.sum = record.getSum();
    this.time = record.getTime();
    this.updateTime = record.getUpdateTime();
    this.extensions = record.getExtensions().toBuilder();
  }

  /**
   * Sets the Base Name ({@code bn}).
   *
   * @param baseName base name or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder baseName(@Nullable String baseName) {
    this.baseName = baseName;
    return this;
  }

  /**
   * Sets the Base Time ({@code bt}).
   *
   * @param baseTime finite base time or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder baseTime(@Nullable Number baseTime) {
    this.baseTime = toFiniteDouble(SenmlTextFormat.BASE_TIME, baseTime);
    return this;
  }

  /**
   * Sets the Base Unit ({@code bu}).
   *
   * @param baseUnit base unit or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder baseUnit(@Nullable String baseUnit) {
    this.baseUnit = baseUnit;
    return this;
  }

  /**
   * Sets the Base Value ({@code bv}).
   *
   * @param baseValue finite base value or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder baseValue(@Nullable Number baseValue) {
    this.baseValue = toFiniteDouble(SenmlTextFormat.BASE_VALUE, baseValue);
    return this;
  }

  /**
   * Sets the Base Sum ({@code bs}).
   *
   * @param baseSum finite base sum or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder baseSum(@Nullable Number baseSum) {
    this.baseSum = toFiniteDouble(SenmlTextFormat.BASE_SUM, baseSum);
    return this;
  }

  /**
   * Sets the Base Version ({@code bver}).
   *
   * @param baseVersion base version or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder baseVersion(@Nullable Integer baseVersion) {
    this.baseVersion = baseVersion;
    return this;
  }

  /**
   * Sets the Name ({@code n}).
   *
   * @param name name or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder name(@Nullable String name) {
    this.name = name;
    return this;
  }

  /**
   * Sets the Unit ({@code u}).
   *
   * @param unit unit or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder unit(@Nullable String unit) {
    this.unit = unit;
    return this;
  }

  /**
   * Sets the numeric Value ({@code v}).
   *
   * @param value finite value or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder value(@Nullable Number value) {
    this.value = toFiniteDouble(SenmlTextFormat.VALUE, value);
    return this;
  }

  /**
   * Sets the String Value ({@code vs}).
   *
   * @param stringValue string value or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder stringValue(@Nullable String stringValue) {
    this.stringValue = stringValue;
    return this;
  }

  /**
   * Sets the Boolean Value ({@code vb}).
   *
   * @param booleanValue boolean value or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder booleanValue(@Nullable Boolean booleanValue) {
    this.booleanValue = booleanValue;
    return this;
  }

  /**
   * Sets the Data Value ({@code vd}) from base64url text, as carried in JSON. Padding is optional.
   *
   * @param dataValue base64url-encoded data value or {@code null} to clear
   * @return this builder
   * @throws IllegalArgumentException if the text is not valid base64url
   */
  public SenmlRecordBuilder dataValue(@Nullable String dataValue) {
    if (dataValue == null) {
      this.dataValue = null;
      return this;
    }
    try {
      this.dataValue = Base64.getUrlDecoder().decode(dataValue);
    } catch (IllegalArgumentException e) {
      throw new IllegalArgumentException(
          "SenML field '"
              + SenmlTextFormat.DATA_VALUE
              + "' must be base64url, got '"
              + dataValue
              + "'",
          e);
    }
    return this;
  }

  /**
   * Sets the Data Value ({@code vd}). The array is copied.
   *
   * @param dataValue data value or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder dataValue(byte @Nullable [] dataValue) {
    this.dataValue = dataValue != null ? dataValue.clone() : null;
    return this;
  }

  /**
   * Sets the Sum ({@code s}).
   *
   * @param sum finite sum or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder sum(@Nullable Number sum) {
    this.sum = toFiniteDouble(SenmlTextFormat.SUM, sum);
    return this;
  }

  /**
   * Sets the Time ({@code t}).
   *
   * @param time finite time or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder time(@Nullable Number time) {
    this.time = toFiniteDouble(SenmlTextFormat.TIME, time);
    return this;
  }

  /**
   * Sets the Update Time ({@code ut}).
   *
   * @param updateTime finite update time or {@code null} to clear
   * @return this builder
   */
  public SenmlRecordBuilder updateTime(@Nullable Number updateTime) {
    this.updateTime = toFiniteDouble(SenmlTextFormat.UPDATE_TIME, updateTime);
    return this;
  }

  /**
   * Sets a string extension field, replacing any previous extension of given name.
   *
   * @param name extension name, see {@link SenmlExtensions#isValidName(String)}
   * @param value value
   * @return this builder
   * @throws IllegalArgumentException if the name is not a valid extension name
   */
  public SenmlRecordBuilder extension(String name, String value) {
    extensions.put(name, value);
    return this;
  }

  /**
   * Sets a numeric extension field, replacing any previous extension of given name.
   *
   * @param name extension name, see {@link SenmlExtensions#isValidName(String)}
   * @param value finite value
   * @return this builder
   * @throws IllegalArgumentException if the name is not a valid extension name or the value is not
   *     finite
   */
  public SenmlRecordBuilder extension(String name, Number value) {
    extensions.put(name, value);
    return this;
  }

  /**
   * Sets a boolean extension field, replacing any previous extension of given name.
   *
   * @param name extension name, see {@link SenmlExtensions#isValidName(String)}
   * @param value value
   * @return this builder
   * @throws IllegalArgumentException if the name is not a valid extension name
   */
  public SenmlRecordBuilder extension(String name, boolean value) {
    extensions.put(name, value);
    return this;
  }

  /**
   * Sets an octets extension field, replacing any previous extension of given name. The array is
   * copied.
   *
   * @param name extension name, see {@link SenmlExtensions#isValidName(String)}
   * @param value value
   * @return this builder
   * @throws IllegalArgumentException if the name is not a valid extension name
   */
  public SenmlRecordBuilder extension(String name, byte[] value) {
    extensions.put(name, value);
    return this;
  }

  /**
   * Removes extension field of given name, if present.
   *
   * @param name extension name
   * @return this builder
   */
  public SenmlRecordBuilder removeExtension(String name) {
    extensions.remove(name);
    return this;
  }

  /**
   * Replaces all extension fields with given ones.
   *
   * @param extensions new extensions
   * @return this builder
   */
  public SenmlRecordBuilder extensions(SenmlExtensions extensions) {
    this.extensions = extensions.toBuilder();
    return this;
  }

  /**
   * Creates an immutable {@link SenmlRecord} from the current state of this builder.
   *
   * @return new record
   */
  public SenmlRecord build() {
    return new SenmlRecord(this);
  }

  @Override
  public String toString() {
    return new SenmlRecord(this).toString("SenmlRecordBuilder");
  }

  /**
   * Converts a number to {@code double}. A {@link Float} is converted through its decimal
   * representation, so that e.g. {@code 23.1f} becomes {@code 23.1} rather than {@code
   * 23.100000381469727}, as plain widening would give. Other types are converted with {@link
   * Number#doubleValue()}. Non-finite values are kept as-is.
   *
   * @param value value to convert
   * @return converted value
   */
  static double toDouble(Number value) {
    if (value instanceof Float) {
      return Double.parseDouble(value.toString());
    }
    return value.doubleValue();
  }

  private static @Nullable Double toFiniteDouble(String label, @Nullable Number number) {
    if (number == null) {
      return null;
    }
    double result = toDouble(number);
    if (!Double.isFinite(result)) {
      throw new IllegalArgumentException(
          "SenML field '" + label + "' must be finite, got " + number);
    }
    return result;
  }
}
