package org.graalvm.vm.trcview.analysis.type;

import java.util.Collections;
import java.util.List;
import java.util.Set;

public class TypeAlias extends UserDefinedType {
    private Type type;

    public TypeAlias(String name, Type type) {
        super(name);
        this.type = type;
    }

    public Type getType() {
        return type;
    }

    @Override
    public List<UserDefinedType> getReferencedTypes(Set<UserDefinedType> ignored) {
        if (type.getType() == DataType.STRUCT) {
            return type.getStruct().getReferencedTypes(ignored);
        } else if (type.getType() == DataType.UNION) {
            return type.getUnion().getReferencedTypes(ignored);
        } else {
            return Collections.emptyList();
        }
    }

    @Override
    public String toString() {
        return "typedef " + type.toString() + " " + getName() + ";";
    }
}
