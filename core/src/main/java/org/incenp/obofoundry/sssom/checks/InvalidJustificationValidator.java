/*
 * SSSOM-Java - SSSOM library for Java
 * Copyright © 2026 Damien Goutte-Gattat
 * 
 * This program is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the Gnu General Public License
 * along with this program. If not, see <http://www.gnu.org/licenses/>.
 */

package org.incenp.obofoundry.sssom.checks;

import org.incenp.obofoundry.sssom.ValidationError;
import org.incenp.obofoundry.sssom.model.Mapping;
import org.incenp.obofoundry.sssom.model.MappingJustification;
import org.incenp.obofoundry.sssom.model.MappingSet;
import org.incenp.obofoundry.sssom.model.Version;

/**
 * Checks that a mapping has a valid mapping justification.
 * <p>
 * This is kept separate from the check that a mapping <em>has</em> a mapping
 * justification at all so that we can enable this check only at the highest
 * level of validation.
 */
public class InvalidJustificationValidator implements IMappingSetValidator, IMappingValidator {

    private Version targetVersion = Version.LATEST;

    @Override
    public ValidationError validate(Mapping mapping) {
        String value = mapping.getMappingJustification();
        if ( value != null ) {
            MappingJustification justification = MappingJustification.fromString(value);
            if ( justification == null || !justification.getVersion().isCompatibleWith(targetVersion) ) {
                return ValidationError.INVALID_JUSTIFICATION;
            }
        }
        return null;
    }

    @Override
    public ValidationError validate(MappingSet ms) {
        // The allowed justification values depend on the version of the SSSOM
        // specification the set declares to be compliant with.
        Version setVersion = ms.getSssomVersion();
        if ( setVersion != null && setVersion != Version.UNKNOWN ) {
            targetVersion = setVersion;
        }
        return null;
    }
}
