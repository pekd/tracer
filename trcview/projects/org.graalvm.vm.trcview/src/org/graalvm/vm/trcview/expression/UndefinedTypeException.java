package org.graalvm.vm.trcview.expression;

import java.text.ParseException;

@SuppressWarnings("serial")
public class UndefinedTypeException extends ParseException {
    private final String name;

    public UndefinedTypeException(String s, int errorOffset, String name) {
        super(s, errorOffset);
        this.name = name;
    }

    public String getTypeName() {
        return name;
    }
}
