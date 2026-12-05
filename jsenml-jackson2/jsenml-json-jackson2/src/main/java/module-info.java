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

import io.github.jsenml.json.jackson2.JacksonSenmlJsonCodecProvider;
import io.github.jsenml.json.jackson2.SenmlJsonJacksonModule;
import io.github.jsenml.json.spi.SenmlJsonCodecProvider;
import org.jspecify.annotations.NullMarked;

/**
 * Jackson 2 backend for JSenML, SenML (RFC 8428) library for Java.
 *
 * @see io.github.jsenml.json.jackson2.JacksonSenmlJsonCodec
 * @see SenmlJsonJacksonModule
 */
@NullMarked
@SuppressWarnings("module") // version in the module name, like in the package and artifact
module io.github.jsenml.json.jackson2 {
  requires static org.jspecify;
  requires transitive com.fasterxml.jackson.core;
  requires transitive com.fasterxml.jackson.databind;
  requires transitive io.github.jsenml.json;

  exports io.github.jsenml.json.jackson2;

  provides SenmlJsonCodecProvider with
      JacksonSenmlJsonCodecProvider;
  provides com.fasterxml.jackson.databind.Module with
      SenmlJsonJacksonModule;
}
