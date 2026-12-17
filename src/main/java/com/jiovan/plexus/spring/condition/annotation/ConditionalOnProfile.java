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

package com.jiovan.plexus.spring.condition.annotation;


import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.context.annotation.Conditional;
import com.jiovan.plexus.spring.condition.evaluation.OnProfileCondition;


/**
 * Annotation being active when matching the profile expression
 *
 * @author David Hsing
 *
 * @see org.springframework.context.annotation.Profile
 * @see org.springframework.core.env.Profiles#of(String...)
 */
@Target(value = {ElementType.TYPE, ElementType.METHOD})
@Retention(value = RetentionPolicy.RUNTIME)
@Documented
@Conditional(value = OnProfileCondition.class)
@SuppressWarnings("unused")
public @interface ConditionalOnProfile {
    /**
     * The profile expression to evaluate, for example {@code prd} or {@code prd &amp; uat}
     *
     * @return the expected profile expression
     */
    String value();

    /**
     * Specify if the profile names in the expression are case-sensitive
     *
     * @return whether the profile names are case-sensitive or not
     */
    boolean caseSensitive() default false;
}
