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

import io.github.jsenml.cbor.jackson.JacksonSenmlCborCodecProvider;
import io.github.jsenml.cbor.spi.SenmlCborCodecProvider;
import org.jspecify.annotations.NullMarked;

/**
 * Jackson 3 CBOR backend for JSenML, SenML (RFC 8428) library for Java.
 *
 * @see io.github.jsenml.cbor.jackson.JacksonSenmlCborCodec
 * @see io.github.jsenml.cbor.jackson.SenmlCborJacksonModule
 */
@NullMarked
module io.github.jsenml.cbor.jackson {
  requires static org.jspecify;
  requires transitive io.github.jsenml.cbor;
  requires transitive tools.jackson.dataformat.cbor;

  exports io.github.jsenml.cbor.jackson;

  provides SenmlCborCodecProvider with
      JacksonSenmlCborCodecProvider;
}
