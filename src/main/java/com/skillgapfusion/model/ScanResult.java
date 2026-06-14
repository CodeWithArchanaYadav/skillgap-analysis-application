package com.skillgapfusion.model;

import java.util.ArrayList;
import java.util.List;

public class ScanResult {
    private List<String> found;
    private List<String> missing;
    private int matchPercent;

    public ScanResult() {
        this.found = new ArrayList<>();
        this.missing = new ArrayList<>();
        this.matchPercent = 0;
    }

    public ScanResult(List<String> found, List<String> missing, int matchPercent) {
        this.found   = found   != null ? new ArrayList<>(found)   : new ArrayList<>();
        this.missing = missing != null ? new ArrayList<>(missing) : new ArrayList<>();
        this.matchPercent = matchPercent;
    }

    // Thymeleaf resolves 'resumeScan.found' → getFound(), 'resumeScan.missing' → getMissing()
    public List<String> getFound()       { return found   != null ? found   : new ArrayList<>(); }
    public List<String> getMissing()     { return missing != null ? missing : new ArrayList<>(); }
    public int          getMatchPercent(){ return matchPercent; }
}
