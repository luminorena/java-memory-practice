package training.m1;

import java.util.ArrayList;
import java.util.List;

public class Solution {

    int maxMsgCount = 3;

    List<String> list = new ArrayList<>();

    public void add(String message) {
        list.add(message);

        if (list.size() > maxMsgCount) {
            list.removeFirst();
        }
    }

    public List<String> recent() {
        return new ArrayList<>(list);
    }
}
