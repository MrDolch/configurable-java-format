/*
 * Copyright 2016 Google Inc.
 *
 * Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software distributed under the License
 * is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express
 * or implied. See the License for the specific language governing permissions and limitations under
 * the License.
 */

package com.google.googlejavaformat.java;

import static com.google.common.truth.Truth.assertThat;
import static org.junit.Assert.assertThrows;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;

/// Tests for the `--width` option and for passing the width via the `JAVA_FORMAT_WIDTH`
/// environment variable.
@RunWith(JUnit4.class)
public class WidthOptionTest {

    @Test
    public void widthDefaultsTo100() {
        assertThat(CommandLineOptionsParser.parse(Arrays.asList()).maxLineLength()).isEqualTo(100);
    }

    @Test
    public void widthOptionSetsMaxLineLength() {
        assertThat(CommandLineOptionsParser.parse(Arrays.asList("--width=120")).maxLineLength())
                .isEqualTo(120);
        assertThat(CommandLineOptionsParser.parse(Arrays.asList("--width", "120")).maxLineLength())
                .isEqualTo(120);
    }

    @Test
    public void widthAliasesSetMaxLineLength() {
        assertThat(CommandLineOptionsParser.parse(Arrays.asList("-width=120")).maxLineLength())
                .isEqualTo(120);
        assertThat(CommandLineOptionsParser.parse(Arrays.asList("-width", "120")).maxLineLength())
                .isEqualTo(120);
        assertThat(CommandLineOptionsParser.parse(Arrays.asList("-w", "120")).maxLineLength())
                .isEqualTo(120);
        assertThat(
                CommandLineOptionsParser.parse(Arrays.asList("-max-line-length", "120"))
                        .maxLineLength())
                .isEqualTo(120);
    }

    @Test
    public void widthOptionRejectsOutOfRangeValue() {
        IllegalArgumentException e =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> CommandLineOptionsParser.parse(Arrays.asList("--width=0")));
        assertThat(e).hasMessageThat().contains("invalid --width: 0 (must be between 1 and 999)");

        e =
                assertThrows(
                        IllegalArgumentException.class,
                        () -> CommandLineOptionsParser.parse(Arrays.asList("--width=1000")));
        assertThat(e).hasMessageThat().contains("invalid --width: 1000 (must be between 1 and 999)");

        assertThat(CommandLineOptionsParser.parse(Arrays.asList("--width=999")).maxLineLength())
                .isEqualTo(999);
    }

    @Test
    public void widthFromEnvironment() {
        Map<String, String> environment = Map.of("JAVA_FORMAT_WIDTH", "120");
        List<String> expandedOptions = new ArrayList<>();
        CommandLineOptionsParser.expandEnvironmentParams(environment, expandedOptions);
        assertThat(expandedOptions).containsExactly("-width", "120");

        // The expanded options must be picked up by the parser, so the width is applied.
        assertThat(CommandLineOptionsParser.parse(expandedOptions).maxLineLength()).isEqualTo(120);
    }

    @Test
    public void widthEnvironmentNotSet() {
        Map<String, String> environment = Map.of("JAVA_FORMAT_HELP", "TRUE");
        List<String> expandedOptions = new ArrayList<>();
        CommandLineOptionsParser.expandEnvironmentParams(environment, expandedOptions);
        assertThat(expandedOptions).containsExactly("-help");
    }
}