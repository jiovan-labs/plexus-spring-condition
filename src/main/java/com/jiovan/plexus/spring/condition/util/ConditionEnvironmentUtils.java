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


import java.lang.annotation.Annotation;
import java.util.regex.Pattern;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.springframework.boot.autoconfigure.condition.ConditionMessage;
import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import com.jiovan.plexus.common.toolkit.util.EnvVariableWraps;
import com.jiovan.plexus.common.toolkit.util.RegexUtilsWraps;
import com.jiovan.plexus.common.toolkit.util.StringUtilsWraps;


/**
 * Utilities for evaluation system environment
 *
 * @author David Hsing
 */
@SuppressWarnings("unused")
public abstract class ConditionEnvironmentUtils {
    /**
     * Evaluates an environment variable against an expected value, optionally as a regular expression.
     *
     * @param conditionClass the annotation class declaring the condition
     * @param attributeName the name of the annotation attribute being checked
     * @param environmentName the name of the environment variable to read; {@code null} is returned when the name is blank
     *                        or the variable is undefined, while a defined variable with an empty value yields {@code ""}
     * @param havingValue the expected value or regular expression
     * @param caseSensitive whether the comparison is case-sensitive
     * @param regex whether the expected value is a regular expression
     *
     * @return an outcome indicating whether the environment variable matches the expected value
     */
    @Nonnull
    public static ConditionOutcome matchEnvVariable(@Nonnull Class<? extends Annotation> conditionClass, @Nonnull String attributeName, @Nonnull String environmentName, @Nullable String havingValue, boolean caseSensitive, boolean regex) {
        ConditionMessage.Builder builder = ConditionMessage.forCondition(conditionClass);
        String quotation = StringUtilsWraps.quoteDouble(environmentName);
        String environmentValue = EnvVariableWraps.getVariable(environmentName);
        boolean matched;
        if (regex) {
            if (environmentValue == null) {
                return ConditionOutcome.noMatch(builder.notAvailable(quotation));
            }
            Pattern pattern = RegexUtilsWraps.compilePattern(havingValue, caseSensitive ? 0 : Pattern.CASE_INSENSITIVE);
            if (pattern == null) {
                return ConditionOutcome.noMatch(builder.because(ConditionBecauseUtils.illegalAttribute(attributeName)));
            }
            matched = pattern.matcher(environmentValue).matches();
        } else {
            matched = caseSensitive ? StringUtilsWraps.equals(havingValue, environmentValue) : StringUtilsWraps.equalsIgnoreCase(havingValue, environmentValue);
        }
        return matched ? ConditionOutcome.match(builder.available(quotation)) : ConditionOutcome.noMatch(builder.notAvailable(quotation));
    }
}
