package org.graalvm.vm.trcview.analysis.type;

import java.util.List;
import java.util.Set;

public abstract class UserDefinedType {
    private String name;

    protected UserDefinedType(String name) {
        this.name = name;
    }

    void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public abstract List<UserDefinedType> getReferencedTypes(Set<UserDefinedType> ignored);

    @Override
    public abstract String toString();
}
