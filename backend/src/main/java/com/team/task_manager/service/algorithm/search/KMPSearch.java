package com.team.task_manager.service.algorithm.search;

import com.team.task_manager.repository.task.entity.TaskDto;
import java.util.ArrayList;
import java.util.List;

public class KMPSearch {
    public static List<TaskDto> search(List<TaskDto> tasks, String query) {
        List<TaskDto> result = new ArrayList<>();
        if (query == null || query.isBlank()) {
            return result;
        }

        String pattern = query.toLowerCase();

        int[] lps = prefixFunction(pattern);

        for (TaskDto task : tasks) {
            if (task.name() != null) {
                String text = task.name()
                        .toLowerCase();
                if (contains(text, pattern, lps)) {
                    result.add(task);
                }
            }
        }
        return result;
    }

    private static boolean contains(String text, String pattern, int[] lps) {
        int i = 0;
        int j = 0;

        while (i < text.length()) {
            if (pattern.charAt(j) == text.charAt(i)) {
                i++;
                j++;
            }
            if (j == pattern.length()) {
                return true;
            } else if (i < text.length() && pattern.charAt(j) != text.charAt(i)) {
                if (j != 0) {
                    j = lps[j - 1];
                } else {
                    i++;
                }
            }
        }
        return false;
    }

    private static int[] prefixFunction(String pattern) {
        int[] lps = new int[pattern.length()];
        int len = 0;
        int i = 1;

        while (i < pattern.length()) {
            if (pattern.charAt(i) == pattern.charAt(len)) {
                len++;
                lps[i] = len;
                i++;
            } else {
                if (len != 0) {
                    len = lps[len - 1];
                } else {
                    lps[i] = 0;
                    i++;
                }
            }
        }
        return lps;
    }
}
