/*
 * Copyright (c) 2026 Jiovan Ltd. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.jiovan.plexus.spring.condition.util;


import java.util.List;
import jakarta.annotation.Nonnull;
import org.springframework.core.annotation.MergedAnnotation;
import org.springframework.core.annotation.MergedAnnotations;
import org.springframework.core.type.AnnotatedTypeMetadata;


/**
 * Utilities for exposing a single annotation as {@link AnnotatedTypeMetadata}.
 *
 * @author David Hsing
 *
 * @see org.springframework.boot.autoconfigure.condition.AnyNestedCondition
 */
@SuppressWarnings("unused")
public abstract class ConditionMetadataUtils {
    /**
     * Returns a metadata view that exposes only the given annotation.
     *
     * <p>All {@link AnnotatedTypeMetadata} attribute lookups are derived from
     * {@link AnnotatedTypeMetadata#getAnnotations()}, so overriding that single method is
     * sufficient for nested conditions to read the replacement annotation. This avoids
     * reflective access to Spring internal metadata fields, which changed on Java 24+.
     *
     * @param annotation the annotation to expose
     *
     * @return a metadata view of the annotation
     */
    @Nonnull
    public static AnnotatedTypeMetadata subMetadata(@Nonnull MergedAnnotation<?> annotation) {
        return new AnnotatedTypeMetadata() {
            @Override
            @Nonnull
            public MergedAnnotations getAnnotations() {
                return MergedAnnotations.of(List.of(annotation));
            }
        };
    }
}
