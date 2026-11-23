/*
 * SSSOM-Java - SSSOM library for Java
 * Copyright © 2024,2026 Damien Goutte-Gattat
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

package org.incenp.obofoundry.sssom;

import java.util.ArrayList;
import java.util.EnumSet;

import org.incenp.obofoundry.sssom.checks.DuplicatedRecordIdValidator;
import org.incenp.obofoundry.sssom.checks.IMappingSetValidator;
import org.incenp.obofoundry.sssom.checks.IMappingValidator;
import org.incenp.obofoundry.sssom.checks.InvalidJustificationValidator;
import org.incenp.obofoundry.sssom.checks.MissingJustificationValidator;
import org.incenp.obofoundry.sssom.checks.MissingLicenseValidator;
import org.incenp.obofoundry.sssom.checks.MissingObjectValidator;
import org.incenp.obofoundry.sssom.checks.MissingPredicateValidator;
import org.incenp.obofoundry.sssom.checks.MissingRecordIdValidator;
import org.incenp.obofoundry.sssom.checks.MissingReviewerValidator;
import org.incenp.obofoundry.sssom.checks.MissingSetIdValidator;
import org.incenp.obofoundry.sssom.checks.MissingSubjectValidator;
import org.incenp.obofoundry.sssom.checks.PredicateTypeValidator;
import org.incenp.obofoundry.sssom.checks.RedefinedBuiltinPrefixValidator;
import org.incenp.obofoundry.sssom.model.Mapping;
import org.incenp.obofoundry.sssom.model.MappingSet;
import org.incenp.obofoundry.sssom.model.Version;

/**
 * Helper class to validate MappingSet and Mapping objects.
 * <p>
 * This class is primarily intended to be used internally by the parsers for
 * post-parsing validation, to ensure that the parsed objects are compliant with
 * the requirements from the SSSOM specification. However it may also be used
 * independently of the parsers, for example to validate a set that was
 * constructed <em>ex nihilo</em>.
 */
public class Validator {

    private ArrayList<IMappingSetValidator> setValidators = new ArrayList<>();
    private ArrayList<IMappingValidator> mappingValidators = new ArrayList<>();

    /**
     * Creates a new instance.
     */
    public Validator() {
        this(ValidationLevel.FULL);
    }

    /**
     * Creates a new instance with the specified validation level.
     * 
     * @param validationLevel Indicates which checks should be performed.
     */
    public Validator(ValidationLevel validationLevel) {
        switch ( validationLevel ) {
        case DISABLED:
            break;

        case FULL:
            MissingRecordIdValidator v1 = new MissingRecordIdValidator();
            DuplicatedRecordIdValidator v2 = new DuplicatedRecordIdValidator();
            InvalidJustificationValidator v3 = new InvalidJustificationValidator();
            setValidators.add(v1);
            setValidators.add(v2);
            setValidators.add(v3);
            mappingValidators.add(v1);
            mappingValidators.add(v2);
            mappingValidators.add(v3);
            // Fall-through

        case EXTENDED:
            setValidators.add(new MissingSetIdValidator());
            setValidators.add(new MissingLicenseValidator());
            setValidators.add(new RedefinedBuiltinPrefixValidator());
            mappingValidators.add(new MissingReviewerValidator());
            // Fall-through

        case MINIMAL:
            mappingValidators.add(new MissingSubjectValidator());
            mappingValidators.add(new MissingObjectValidator());
            mappingValidators.add(new MissingPredicateValidator());
            mappingValidators.add(new MissingJustificationValidator());
            mappingValidators.add(new PredicateTypeValidator());
            break;
        }
    }

    /**
     * Checks whether the given mapping set, including the mappings it contains, is
     * valid.
     * 
     * @param ms The mapping set to validate.
     * @return A set of all the validation errors encountered when checking the
     *         mapping set (will be empty if the mapping set is in fact valid).
     */
    public EnumSet<ValidationError> validate(MappingSet ms) {
        return validate(ms, true);
    }

    /**
     * Checks whether the given mapping set is valid.
     * <p>
     * This method allows to skip checking the individual mappings if the set itself
     * is invalid.
     * 
     * @param ms                  The mapping set to validate.
     * @param alwaysCheckMappings If {@code true}, individual mappings will always
     *                            be checked; otherwise, they will be checked only
     *                            if there are no errors already at the level of the
     *                            mapping set.
     * @return A set of all the validation errors encountered when checking the
     *         mapping set (will be empty if the mapping set is in fact valid).
     */
    public EnumSet<ValidationError> validate(MappingSet ms, boolean alwaysCheckMappings) {
        EnumSet<ValidationError> result = EnumSet.noneOf(ValidationError.class);

        for ( IMappingSetValidator validator : setValidators ) {
            ValidationError error = validator.validate(ms);
            if ( error != null ) {
                result.add(error);
            }
        }

        if ( (!result.isEmpty() && !alwaysCheckMappings) || mappingValidators.isEmpty() ) {
            return result;
        }

        for ( Mapping m : ms.getMappings() ) {
            for ( IMappingValidator validator : mappingValidators ) {
                ValidationError error = validator.validate(m);
                if ( error != null ) {
                    result.add(error);
                }
            }
        }
        return result;
    }

    /**
     * Checks whether the given mapping set is valid, and throws an exception if it
     * is not.
     * 
     * @param ms The mapping set to validate.
     * @throws SSSOMFormatException If the mapping set is invalid.
     */
    public void check(MappingSet ms) throws SSSOMFormatException {
        EnumSet<ValidationError> result = validate(ms, false);
        if ( !result.isEmpty() ) {
            throw new SSSOMFormatException(ValidationError.getMessage(result));
        }
    }

    /**
     * Validates an individual mapping.
     * 
     * @param mapping   The mapping to validate.
     * @param earlyExit If {@code true}, the method will return at most one
     *                  validation error. Otherwise all validation steps are
     *                  performed regardless of the result of the previous steps.
     * @return A set of all the validation errors encountered when checking the
     *         mapping set (will be empty if the mapping set is in fact valid).
     */
    public EnumSet<ValidationError> validate(Mapping mapping, boolean earlyExit) {
        EnumSet<ValidationError> result = EnumSet.noneOf(ValidationError.class);
        for ( IMappingValidator v : mappingValidators ) {
            if ( v instanceof IMappingSetValidator ) {
                continue;
            }
            ValidationError error = v.validate(mapping);
            if ( error != null ) {
                result.add(error);
                if ( earlyExit ) {
                    break;
                }
            }
        }
        return result;
    }

    /**
     * Validates an individual mapping. This method checks that the slots that are
     * required by the specification are present and non-empty.
     * 
     * @param mapping The mapping to validate.
     * @return An error message if the mapping is invalid, otherwise {@code null}.
     * @deprecated Use {@link #validate(Mapping, boolean)} instead, or
     *             {@link #validate(MappingSet)} to validate an entire mapping set.
     */
    @Deprecated
    public String validate(Mapping mapping) {
        for ( IMappingValidator v : mappingValidators ) {
            ValidationError error = v.validate(mapping);
            if ( error != null ) {
                return error.getMessage();
            }
        }
        return null;
    }

    /**
     * Gets the minimum version of the SSSOM specification that the given set is
     * compliant with.
     * <p>
     * FIXME: This does not really have anything to do with “validation”, so this
     * class may not be the best place for such a method.
     * 
     * @param set The set whose compliance is to be checked.
     * @return The earliest version of the SSSOM specification that defines all
     *         slots and values required by the set.
     * 
     * @deprecated Use {@link Version#getCompliantVersion(MappingSet)} instead.
     */
    @Deprecated
    public Version getCompliantVersion(MappingSet set) {
        return Version.getCompliantVersion(set);
    }
}
