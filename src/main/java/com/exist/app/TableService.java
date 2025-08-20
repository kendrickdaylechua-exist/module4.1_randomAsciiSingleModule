package com.exist.app;

import java.util.*;

interface TableService {
    void run(String[] args);
    void printTable();
    void search();
    void edit();
    boolean editCheckKeyValue(int editRow, int editColumn);
    void addRow();
    void sort();
    boolean checkSortingOption(String userInput, int sortRow, String sortingOption);
    void reset();
}
