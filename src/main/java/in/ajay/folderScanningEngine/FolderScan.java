package in.ajay.folderScanningEngine;

import java.util.ArrayList;
import java.util.Comparator;

public class FolderScan {
    public String name;
    String path;
    public long TotalSize;
    public int percentageOfTotalSize;
    public  ArrayList<FolderScan> subFolderScanList;
    public  boolean isFile;

    public FolderScan(String name, String path, boolean isFile) {
        this.name = name;
        this.path = path;
        this.isFile = isFile;

        this.subFolderScanList = new ArrayList<>();
    }

    public void setTotalSize(long totalSize) {
        TotalSize = totalSize;
    }

    public void calculateTotalSize(){
        this.TotalSize = 0;

        for(var scan: subFolderScanList){
            this.TotalSize += scan.TotalSize;
        }
        this.sortChildrenBySize();
        this.calculateItemSizePercentages();
    }

    private void calculateItemSizePercentages(){

        if(this.TotalSize>0) {

            for (var scan : subFolderScanList) {
                if (scan.TotalSize > 0) {
                    scan.percentageOfTotalSize = (int) (((float)scan.TotalSize / (float)this.TotalSize) * 100);
                }
            }
        }
    }

    private void sortChildrenBySize(){
        this.subFolderScanList.sort(new Comparator<FolderScan>() {
            @Override
            public int compare(FolderScan o1, FolderScan o2) {
                if(o1.TotalSize > o2.TotalSize) return -1;
                if(o1.TotalSize < o2.TotalSize) return 1;
                return 0;
            }
        });
    }
}
