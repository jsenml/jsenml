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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.StringJoiner;
import java.util.function.Predicate;
import org.jspecify.annotations.Nullable;

/**
 * Immutable, ordered set of extension fields of a {@link SenmlRecord}, i.e. fields not defined by
 * RFC 8428 itself, as allowed by <a href="https://www.rfc-editor.org/rfc/rfc8428#section-4.4">RFC
 * 8428, Section 4.4</a>.
 *
 * <p>Values are scalars only: {@code String}, finite number ({@code Double}), {@code Boolean} or
 * octets ({@code byte[]}). Names follow the SenML label syntax and must not collide with registered
 * labels (see {@link #isValidName(String)}). Names ending with {@code _} denote extensions that are
 * mandatory to understand; names starting with {@code b} denote base extensions.
 *
 * <p>Use {@link SenmlRecordBuilder#extension(String, String)} and its overloads, or {@link
 * #builder()}, to create instances.
 */
public final class SenmlExtensions implements Serializable {

  @Serial //
  private static final long serialVersionUID = 1L;

  private static final SenmlExtensions EMPTY = new SenmlExtensions(Collections.emptyMap());

  private final Map<String, Object> values;

  SenmlExtensions(Map<String, Object> values) {
    this.values = values;
  }

  /**
   * Returns an empty set of extensions.
   *
   * @return empty extensions
   */
  public static SenmlExtensions empty() {
    return EMPTY;
  }

  /**
   * Creates a new, empty builder.
   *
   * @return new builder
   */
  public static SenmlExtensionsBuilder builder() {
    return new SenmlExtensionsBuilder();
  }

  /**
   * Returns whether given name can be used for an extension field: it must follow the SenML label
   * syntax ({@code [A-Za-z0-9][-_:.A-Za-z0-9]*}) and must not be a label registered by RFC 8428.
   *
   * @param name name to check
   * @return {@code true} if the name is a valid extension name
   */
  public static boolean isValidName(String name) {
    return SenmlTextFormat.isValidLabel(name) && SenmlTextFormat.isExtensionLabel(name);
  }

  /**
   * Creates a builder initialized with all extensions of this instance.
   *
   * @return new builder
   */
  public SenmlExtensionsBuilder toBuilder() {
    return new SenmlExtensionsBuilder(values);
  }

  /**
   * Returns names of all extensions, in insertion order.
   *
   * @return unmodifiable set of names
   */
  public Set<String> names() {
    return Collections.unmodifiableSet(values.keySet());
  }

  /**
   * Returns whether an extension with given name is present.
   *
   * @param name extension name
   * @return {@code true} if present
   */
  public boolean contains(String name) {
    return values.containsKey(name);
  }

  /**
   * Returns number of extensions.
   *
   * @return number of extensions
   */
  public int size() {
    return values.size();
  }

  /**
   * Returns whether there are no extensions.
   *
   * @return {@code true} if there are no extensions
   */
  public boolean isEmpty() {
    return values.isEmpty();
  }

  /**
   * Returns value of given extension, as {@code String}, {@code Double}, {@code Boolean} or a copy
   * of the {@code byte[]}.
   *
   * @param name extension name
   * @return value or {@code null} if absent
   */
  public @Nullable Object get(String name) {
    Object value = values.get(name);
    return value instanceof byte[] bytes ? bytes.clone() : value;
  }

  /**
   * Returns value of given string extension.
   *
   * @param name extension name
   * @return value or {@code null} if absent
   * @throws IllegalStateException if the extension is present but not a string
   */
  public @Nullable String getString(String name) {
    return typed(name, String.class);
  }

  /**
   * Returns value of given numeric extension.
   *
   * @param name extension name
   * @return value or {@code null} if absent
   * @throws IllegalStateException if the extension is present but not a number
   */
  public @Nullable Double getNumber(String name) {
    return typed(name, Double.class);
  }

  /**
   * Returns value of given boolean extension.
   *
   * @param name extension name
   * @return value or {@code null} if absent
   * @throws IllegalStateException if the extension is present but not a boolean
   */
  public @Nullable Boolean getBoolean(String name) {
    return typed(name, Boolean.class);
  }

  /**
   * Returns a copy of value of given octets extension.
   *
   * @param name extension name
   * @return value or {@code null} if absent
   * @throws IllegalStateException if the extension is present but not octets
   */
  public byte @Nullable [] getBytes(String name) {
    byte[] bytes = typed(name, byte[].class);
    return bytes != null ? bytes.clone() : null;
  }

  /**
   * Returns extensions whose names match given predicate, in the same order.
   *
   * @param filter predicate on extension names
   * @return matching extensions
   */
  static SenmlExtensions filter(SenmlExtensions extensions, Predicate<String> filter) {
    Map<String, Object> matching = new LinkedHashMap<>();
    extensions.values.forEach((name, value) -> {
      if (filter.test(name)) {
        matching.put(name, value);
      }
    });
    return matching.isEmpty() ? EMPTY : new SenmlExtensions(Collections.unmodifiableMap(matching));
  }

  private <T> @Nullable T typed(String name, Class<T> type) {
    Object value = values.get(name);
    if (value == null) {
      return null;
    }
    if (!type.isInstance(value)) {
      throw new IllegalStateException(
          "Extension '"
              + name
              + "' is "
              + value.getClass().getSimpleName()
              + ", not "
              + type.getSimpleName());
    }
    return type.cast(value);
  }

  @Override
  public boolean equals(@Nullable Object obj) {
    if (this == obj) {
      return true;
    }
    if (!(obj instanceof SenmlExtensions other) || values.size() != other.size()) {
      return false;
    }
    for (Map.Entry<String, Object> entry : values.entrySet()) {
      Object otherValue = other.get(entry.getKey());
      if (!Objects.deepEquals(entry.getValue(), otherValue)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int hashCode() {
    int hash = 0;
    for (Map.Entry<String, Object> entry : values.entrySet()) {
      Object value = entry.getValue();
      int valueHash = value instanceof byte[] bytes ? Arrays.hashCode(bytes) : value.hashCode();
      hash += entry.getKey().hashCode() ^ valueHash;
    }
    return hash;
  }

  @Override
  public String toString() {
    return toString("SenmlExtensions");
  }

  String toString(String typeName) {
    StringJoiner joiner = new StringJoiner(", ", typeName + "[", "]");
    values.forEach((name, value) -> joiner.add(name + "=" + format(value)));
    return joiner.toString();
  }

  static String format(Object value) {
    return value instanceof byte[] bytes
        ? SenmlTextFormat.formatBytes(bytes)
        : String.valueOf(value);
  }
}
