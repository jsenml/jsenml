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
import java.util.Arrays;
import java.util.Objects;
import java.util.StringJoiner;
import org.jspecify.annotations.Nullable;

/**
 * Immutable SenML Record, as defined in <a href="https://www.rfc-editor.org/rfc/rfc8428#section-4">
 * RFC 8428, Section 4</a>.
 *
 * <p>A record holds base fields (applying to this and all following records within a {@link
 * SenmlPack}) and regular fields (applying to this record only). Every field is optional. Numeric
 * fields must be finite.
 *
 * <p>Records are not validated against cross-field SenML rules (e.g. a single value field per
 * record) on construction, so that any wire-level pack can be represented as-is. Use {@link
 * SenmlPack#resolve()} to obtain validated, resolved records.
 *
 * <p>Use {@link #builder()} to create instances and {@link #toBuilder()} to derive modified copies.
 */
public final class SenmlRecord implements Serializable {

  @Serial //
  private static final long serialVersionUID = 1L;

  private final @Nullable String baseName;
  private final @Nullable Double baseTime;
  private final @Nullable String baseUnit;
  private final @Nullable Double baseValue;
  private final @Nullable Double baseSum;
  private final @Nullable Integer baseVersion;
  private final @Nullable String name;
  private final @Nullable String unit;
  private final @Nullable Double value;
  private final @Nullable String stringValue;
  private final @Nullable Boolean booleanValue;
  private final byte @Nullable [] dataValue;
  private final @Nullable Double sum;
  private final @Nullable Double time;
  private final @Nullable Double updateTime;
  private final SenmlExtensions extensions;

  SenmlRecord(SenmlRecordBuilder builder) {
    this.baseName = builder.baseName;
    this.baseTime = builder.baseTime;
    this.baseUnit = builder.baseUnit;
    this.baseValue = builder.baseValue;
    this.baseSum = builder.baseSum;
    this.baseVersion = builder.baseVersion;
    this.name = builder.name;
    this.unit = builder.unit;
    this.value = builder.value;
    this.stringValue = builder.stringValue;
    this.booleanValue = builder.booleanValue;
    this.dataValue = builder.dataValue;
    this.sum = builder.sum;
    this.time = builder.time;
    this.updateTime = builder.updateTime;
    this.extensions = builder.extensions.build();
  }

  /**
   * Creates a new, empty builder.
   *
   * @return new builder
   */
  public static SenmlRecordBuilder builder() {
    return new SenmlRecordBuilder();
  }

  /**
   * Creates a builder initialized with all fields of this record.
   *
   * @return new builder
   */
  public SenmlRecordBuilder toBuilder() {
    return new SenmlRecordBuilder(this);
  }

  /**
   * Returns the Base Name ({@code bn}).
   *
   * @return base name or {@code null} if absent
   */
  public @Nullable String getBaseName() {
    return baseName;
  }

  /**
   * Returns the Base Time ({@code bt}).
   *
   * @return base time or {@code null} if absent
   */
  public @Nullable Double getBaseTime() {
    return baseTime;
  }

  /**
   * Returns the Base Unit ({@code bu}).
   *
   * @return base unit or {@code null} if absent
   */
  public @Nullable String getBaseUnit() {
    return baseUnit;
  }

  /**
   * Returns the Base Value ({@code bv}).
   *
   * @return base value or {@code null} if absent
   */
  public @Nullable Double getBaseValue() {
    return baseValue;
  }

  /**
   * Returns the Base Sum ({@code bs}).
   *
   * @return base sum or {@code null} if absent
   */
  public @Nullable Double getBaseSum() {
    return baseSum;
  }

  /**
   * Returns the Base Version ({@code bver}).
   *
   * @return base version or {@code null} if absent
   */
  public @Nullable Integer getBaseVersion() {
    return baseVersion;
  }

  /**
   * Returns the Name ({@code n}).
   *
   * @return name or {@code null} if absent
   */
  public @Nullable String getName() {
    return name;
  }

  /**
   * Returns the Unit ({@code u}).
   *
   * @return unit or {@code null} if absent
   */
  public @Nullable String getUnit() {
    return unit;
  }

  /**
   * Returns the numeric Value ({@code v}).
   *
   * @return value or {@code null} if absent
   */
  public @Nullable Double getValue() {
    return value;
  }

  /**
   * Returns the String Value ({@code vs}).
   *
   * @return string value or {@code null} if absent
   */
  public @Nullable String getStringValue() {
    return stringValue;
  }

  /**
   * Returns the Boolean Value ({@code vb}).
   *
   * @return boolean value or {@code null} if absent
   */
  public @Nullable Boolean getBooleanValue() {
    return booleanValue;
  }

  /**
   * Returns the Data Value ({@code vd}): octets, carried as base64url text in JSON and as a byte
   * string in CBOR.
   *
   * @return copy of the data value or {@code null} if absent
   */
  public byte @Nullable [] getDataValue() {
    return dataValue != null ? dataValue.clone() : null;
  }

  /**
   * Returns the Sum ({@code s}).
   *
   * @return sum or {@code null} if absent
   */
  public @Nullable Double getSum() {
    return sum;
  }

  /**
   * Returns the Time ({@code t}).
   *
   * @return time or {@code null} if absent
   */
  public @Nullable Double getTime() {
    return time;
  }

  /**
   * Returns the Update Time ({@code ut}).
   *
   * @return update time or {@code null} if absent
   */
  public @Nullable Double getUpdateTime() {
    return updateTime;
  }

  /**
   * Returns whether this record carries any base field.
   *
   * @return {@code true} if any of {@code bn}, {@code bt}, {@code bu}, {@code bv}, {@code bs} or
   *     {@code bver} is present
   */
  public boolean hasBaseFields() {
    return baseName != null
        || baseTime != null
        || baseUnit != null
        || baseValue != null
        || baseSum != null
        || baseVersion != null;
  }

  /**
   * Returns extension fields of this record, i.e. fields not defined by RFC 8428.
   *
   * @return extensions, empty if there are none
   */
  public SenmlExtensions getExtensions() {
    return extensions;
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (this == obj) {
      return true;
    }
    if (!(obj instanceof SenmlRecord other)) {
      return false;
    }
    return Objects.equals(baseName, other.getBaseName())
        && Objects.equals(baseTime, other.getBaseTime())
        && Objects.equals(baseUnit, other.getBaseUnit())
        && Objects.equals(baseValue, other.getBaseValue())
        && Objects.equals(baseSum, other.getBaseSum())
        && Objects.equals(baseVersion, other.getBaseVersion())
        && Objects.equals(name, other.getName())
        && Objects.equals(unit, other.getUnit())
        && Objects.equals(value, other.getValue())
        && Objects.equals(stringValue, other.getStringValue())
        && Objects.equals(booleanValue, other.getBooleanValue())
        && Arrays.equals(dataValue, other.getDataValue())
        && Objects.equals(sum, other.getSum())
        && Objects.equals(time, other.getTime())
        && Objects.equals(updateTime, other.getUpdateTime())
        && extensions.equals(other.getExtensions());
  }

  @Override
  public int hashCode() {
    return Objects.hash(
        baseName,
        baseTime,
        baseUnit,
        baseValue,
        baseSum,
        baseVersion,
        name,
        unit,
        value,
        stringValue,
        booleanValue,
        Arrays.hashCode(dataValue),
        sum,
        time,
        updateTime,
        extensions);
  }

  @Override
  public String toString() {
    return toString("SenmlRecord");
  }

  String toString(String typeName) {
    StringJoiner joiner = new StringJoiner(", ", typeName + "[", "]");
    append(joiner, SenmlTextFormat.BASE_NAME, baseName);
    append(joiner, SenmlTextFormat.BASE_TIME, baseTime);
    append(joiner, SenmlTextFormat.BASE_UNIT, baseUnit);
    append(joiner, SenmlTextFormat.BASE_VALUE, baseValue);
    append(joiner, SenmlTextFormat.BASE_SUM, baseSum);
    append(joiner, SenmlTextFormat.BASE_VERSION, baseVersion);
    append(joiner, SenmlTextFormat.NAME, name);
    append(joiner, SenmlTextFormat.UNIT, unit);
    append(joiner, SenmlTextFormat.TIME, time);
    append(joiner, SenmlTextFormat.UPDATE_TIME, updateTime);
    append(joiner, SenmlTextFormat.VALUE, value);
    append(joiner, SenmlTextFormat.STRING_VALUE, stringValue);
    append(joiner, SenmlTextFormat.BOOLEAN_VALUE, booleanValue);
    if (dataValue != null) {
      append(joiner, SenmlTextFormat.DATA_VALUE, SenmlTextFormat.formatBytes(dataValue));
    }
    append(joiner, SenmlTextFormat.SUM, sum);
    for (String extension : extensions.names()) {
      Object extensionValue = extensions.get(extension);
      if (extensionValue != null) {
        append(joiner, extension, SenmlExtensions.format(extensionValue));
      }
    }
    return joiner.toString();
  }

  private void append(StringJoiner joiner, String label, @Nullable Object value) {
    if (value != null) {
      joiner.add(label + "=" + value);
    }
  }
}
