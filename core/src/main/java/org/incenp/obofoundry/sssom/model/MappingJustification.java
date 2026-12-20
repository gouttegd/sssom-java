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

package org.incenp.obofoundry.sssom.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * The allowed values in the <code>mapping_justification</code> slot.
 * <p>
 * Strictly speaking, the <code>mapping_justification</code> is not enum-typed,
 * but in effect it is only supposed to accept a handful of values from the
 * SEMAPV vocabulary, which are represented by this enumeration.
 */
public enum MappingJustification {
    LEXICAL_MATCHING("LexicalMatching"),
    LOGICAL_REASONING("LogicalReasoning"),
    COMPOSITE_MATCHING("CompositeMatching"),
    UNSPECIFIED_MATCHING("UnspecifiedMatching"),
    SEMANTIC_SIMILARITY_THRESHOLD_MATCHING("SemanticSimilarityThresholdMatching"),
    LEXICAL_SIMILARITY_THRESHOLD_MATCHING("LexicalSimilarityThresholdMatching"),
    MAPPING_CHAINING("MappingChaining"),
    MAPPING_REVIEW("MappingReview"),
    MANUAL_MAPPING_CURATION("ManualMappingCuration"),
    MAPPING_INVERSION("MappingInversion"),
    STRUCTURAL_MATCHING("StructuralMatching"),
    INSTANCE_BASED_MATCHING("InstanceBasedMatching"),
    BACKGROUND_KNOWLEDGE_BASED_MATCHING("BackgroundKnowledgeBasedMatching"),
    MACHINE_LEARNING_BASED_MATCHING("MachineLearningBasedMatching", Version.SSSOM_1_1),
    EMBEDDING_BASED_MATCHING("EmbeddingBasedMatching", Version.SSSOM_1_1),
    TRANSFORMER_BASED_MATCHING("TransformerBasedMatching", Version.SSSOM_1_1),
    GRAPH_REPRESENTATION_LEARNING_BASED_MATCHING("GraphRepresentationLearningBasedMatching", Version.SSSOM_1_1),
    LLM_BASED_MATCHING("LLMBasedMatching", Version.SSSOM_1_1),
    AGENT_BASED_MATCHING("AgentBasedMatching", Version.SSSOM_1_1),
    BOUNDED_PATH_MATCHING("BoundedPathMatching", Version.SSSOM_1_1);

    private final static Map<String, MappingJustification> MAP;

    static {
        Map<String, MappingJustification> map = new HashMap<String, MappingJustification>();
        for ( MappingJustification value : MappingJustification.values() ) {
            map.put(value.toString(), value);
        }

        MAP = Collections.unmodifiableMap(map);
    }

    private String uri;
    private Version since;

    MappingJustification(String name) {
        this(name, Version.SSSOM_1_0);
    }

    MappingJustification(String name, Version version) {
        uri = "https://w3id.org/semapv/vocab/" + name;
        since = version;
    }

    /**
     * The version of the SSSOM specification in which this value was first
     * introduced.
     * 
     * @return The minimal version of SSSOM this value is compliant with.
     */
    public Version getVersion() {
        return since;
    }

    @Override
    public String toString() {
        return uri;
    }

    /**
     * Parses a string into a mapping justification enum value.
     * 
     * @param v The string to parse.
     * @return The corresponding enumeration value, or <code>null</code> if the
     *         provided string does not match any of the allowed values.
     */
    public static MappingJustification fromString(String v) {
        return MAP.get(v);
    }
}
