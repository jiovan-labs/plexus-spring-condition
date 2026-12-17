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
import java.util.Arrays;
import java.util.regex.Pattern;
import jakarta.annotation.Nonnull;
import org.apache.commons.lang3.ArrayUtils;
import org.springframework.boot.autoconfigure.condition.ConditionMessage;
import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import com.jiovan.plexus.common.toolkit.util.ClassLoaderWraps;
import com.jiovan.plexus.common.toolkit.util.RegexUtilsWraps;
import com.jiovan.plexus.common.toolkit.util.StringUtilsWraps;


/**
 * Utilities for evaluation library names
 *
 * @author David Hsing
 */
@SuppressWarnings("unused")
public abstract class ConditionLibraryUtils {
    /**
     * Checks the loaded libraries of the given class loader against an expected value.
     *
     * @param conditionClass the annotation class declaring the condition
     * @param attributeName the name of the annotation attribute being checked
     * @param classLoader the class loader whose loaded libraries are inspected
     * @param libraryName the expected library name or regular expression
     * @param caseSensitive whether the comparison is case sensitive
     * @param regex whether the expected value is a regular expression
     *
     * @return an outcome indicating whether any loaded library matches the expected value
     */
    @Nonnull
    @SuppressWarnings({"DataFlowIssue", "RedundantSuppression"})
    public static ConditionOutcome matchLibraryName(@Nonnull Class<? extends Annotation> conditionClass, @Nonnull String attributeName, @Nonnull ClassLoader classLoader, @Nonnull String libraryName, boolean caseSensitive, boolean regex) {
        ConditionMessage.Builder builder = ConditionMessage.forCondition(conditionClass);
        String[] loadedLibraries = ClassLoaderWraps.getLoadedLibraryNames(classLoader, false);
        if (ArrayUtils.isEmpty(loadedLibraries)) {
            return ConditionOutcome.noMatch(builder.because("property 'loadedLibraryNames' of ClassLoader is empty"));    // $NON-NLS-1$
        }
        String quotation = StringUtilsWraps.quoteDouble(libraryName);
        boolean matched;
        if (regex) {
            Pattern pattern = RegexUtilsWraps.compilePattern(libraryName, caseSensitive ? 0 : Pattern.CASE_INSENSITIVE);
            if (pattern == null) {
                return ConditionOutcome.noMatch(builder.because(ConditionBecauseUtils.illegalAttribute(attributeName)));
            }
            matched = Arrays.stream(loadedLibraries).anyMatch(item -> pattern.matcher(item).matches());
        } else {
            matched = Arrays.stream(loadedLibraries).anyMatch(item -> caseSensitive ? StringUtilsWraps.equals(item, libraryName) : StringUtilsWraps.equalsIgnoreCase(item, libraryName));
        }
        return matched ? ConditionOutcome.match(builder.available(quotation)) : ConditionOutcome.noMatch(builder.notAvailable(quotation));
    }
}
