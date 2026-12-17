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
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionMessage;
import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import com.jiovan.plexus.common.toolkit.util.InetAddressWraps;
import com.jiovan.plexus.common.toolkit.util.RegexUtilsWraps;
import com.jiovan.plexus.common.toolkit.util.StringUtilsWraps;


/**
 * Utilities for evaluation ip address
 *
 * @author David Hsing
 */
@SuppressWarnings("unused")
public abstract class ConditionIpAddressUtils {
    /**
     * Compares the local IP address with an expected value, optionally as a regular expression.
     *
     * @param conditionClass the annotation class declaring the condition
     * @param attributeName the name of the annotation attribute being checked
     * @param ipAddress the expected IP address or regular expression
     * @param regex whether the expected value is a regular expression
     *
     * @return an outcome indicating whether the local IP address matches the expected value
     */
    @Nonnull
    public static ConditionOutcome matchIpAddress(@Nonnull Class<? extends Annotation> conditionClass, @Nonnull String attributeName, @Nonnull String ipAddress, boolean regex) {
        ConditionMessage.Builder builder = ConditionMessage.forCondition(conditionClass);
        String localAddress = InetAddressWraps.getLocalIpAddress();
        if (StringUtils.isBlank(localAddress)) {
            return ConditionOutcome.noMatch(builder.because("the localhost ip address is empty"));
        }
        String quotation = StringUtilsWraps.quoteDouble(ipAddress);
        boolean matched;
        if (regex) {
            Pattern pattern = RegexUtilsWraps.compilePattern(ipAddress);
            if (pattern == null) {
                return ConditionOutcome.noMatch(builder.because(ConditionBecauseUtils.illegalAttribute(attributeName)));
            }
            matched = pattern.matcher(localAddress).matches();
        } else {
            matched = StringUtilsWraps.equals(ipAddress, localAddress);
        }
        return matched ? ConditionOutcome.match(builder.available(quotation)) : ConditionOutcome.noMatch(builder.notAvailable(quotation));
    }
}
