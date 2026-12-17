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

package com.jiovan.plexus.spring.condition.evaluation;


import java.lang.annotation.Annotation;
import jakarta.annotation.Nonnull;
import org.apache.commons.lang3.StringUtils;
import org.springframework.boot.autoconfigure.condition.ConditionMessage;
import org.springframework.boot.autoconfigure.condition.ConditionOutcome;
import org.springframework.boot.autoconfigure.condition.SpringBootCondition;
import org.springframework.context.annotation.ConditionContext;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationAttributes;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.core.type.AnnotatedTypeMetadata;
import org.springframework.util.CollectionUtils;
import com.jiovan.plexus.common.toolkit.util.StringUtilsWraps;
import com.jiovan.plexus.spring.condition.annotation.ConditionalOnProfile;
import com.jiovan.plexus.spring.condition.util.ConditionBecauseUtils;


/**
 * Condition being active when matching the profile expression
 *
 * @author David Hsing
 *
 * @see "org.springframework.context.annotation.ProfileCondition"
 */
@Order(value = Ordered.LOWEST_PRECEDENCE - 1000)
@SuppressWarnings("unused")
public class OnProfileCondition extends SpringBootCondition {
    private static final Class<? extends Annotation> annotation = ConditionalOnProfile.class;

    /**
     * Determines whether the condition declared by {@link ConditionalOnProfile} matches the given metadata.
     *
     * @param context the condition context providing the environment and bean factory
     * @param metadata the metadata of the annotated class or method being evaluated
     *
     * @return the outcome of the condition evaluation
     */
    @Nonnull
    @Override
    @SuppressWarnings("DuplicatedCode")
    public ConditionOutcome getMatchOutcome(@Nonnull ConditionContext context, @Nonnull AnnotatedTypeMetadata metadata) {
        ConditionMessage.Builder builder = ConditionMessage.forCondition(annotation);
        AnnotationAttributes attributes = AnnotationAttributes.fromMap(metadata.getAnnotationAttributes(annotation.getName()));
        if (CollectionUtils.isEmpty(attributes)) {
            return ConditionOutcome.noMatch(builder.because(ConditionBecauseUtils.emptyAttributes(annotation)));
        }
        String profile = attributes.getString("value");    // $NON-NLS-1$
        if (StringUtils.isBlank(profile)) {
            return ConditionOutcome.noMatch(builder.because(ConditionBecauseUtils.missingAttribute("value")));    // $NON-NLS-1$
        }
        boolean caseSensitive = attributes.getBoolean("caseSensitive");    // $NON-NLS-1$
        boolean matched;
        try {
            Environment environment = context.getEnvironment();
            if (caseSensitive) {
                matched = environment.matchesProfiles(profile);
            } else {
                String[] activeProfiles = environment.getActiveProfiles();
                String[] defaultProfiles = environment.getDefaultProfiles();
                matched = Profiles.of(profile).matches(candidate -> StringUtilsWraps.equalsAnyIgnoreCase(candidate, activeProfiles)
                    || (activeProfiles.length == 0 && StringUtilsWraps.equalsAnyIgnoreCase(candidate, defaultProfiles)));
            }
        } catch (Exception ignored) {
            return ConditionOutcome.noMatch(builder.because(ConditionBecauseUtils.illegalAttribute("value")));    // $NON-NLS-1$
        }
        String quotation = StringUtilsWraps.quoteDouble(profile);
        return matched ? ConditionOutcome.match(builder.available(quotation)) : ConditionOutcome.noMatch(builder.notAvailable(quotation));
    }
}
