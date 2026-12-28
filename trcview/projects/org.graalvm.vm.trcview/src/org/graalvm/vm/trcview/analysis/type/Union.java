package org.graalvm.vm.trcview.analysis.type;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public class Union extends UserDefinedType {
    public Union(String name) {
        super(name);
    }

    @Override
    public List<UserDefinedType> getReferencedTypes(Set<UserDefinedType> ignored) {
        return Collections.emptyList();
    }

    @Override
    public String toString() {
        return "union " + getName() + " {}";
    }
}
