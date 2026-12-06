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

package io.github.jsenml.cbor;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class SenmlCborFormatTest {

  @ParameterizedTest
  @ValueSource(strings = {"foo_", "_", "bfoo_", "x-y.z:w_"})
  void givenLabelEndingWithUnderscore_whenCheckingMandatoryToUnderstand_thenReturnsTrue(
      String label) {
    assertThat(SenmlCborFormat.isMandatoryToUnderstand(label)).isTrue();
  }

  @ParameterizedTest
  @ValueSource(strings = {"", "foo", "_foo", "foo_bar", "n", "bn"})
  void givenLabelNotEndingWithUnderscore_whenCheckingMandatoryToUnderstand_thenReturnsFalse(
      String label) {
    assertThat(SenmlCborFormat.isMandatoryToUnderstand(label)).isFalse();
  }
}
