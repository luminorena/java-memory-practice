package training.j4;

import java.util.*;

public class Solution {
    static final List<String> actions = new ArrayList<>();

    static class Parent {
        static {
            actions.add("parent-static");
        }
        {
            actions.add("parent-instance");
        }
        public Parent() {
            actions.add("parent-constructor");
        }
    }

    static class Child extends Parent {
        static {
            actions.add("child-static");
        }
        {
            actions.add("child-instance");
        }
        public Child() {
            actions.add("child-constructor");
        }
    }

    public static List<String> createTwoChildren() {
        new Child();
        new Child();
        return new ArrayList<>(actions);
    }
}