package in.ajay.folderScanningEngine;

import java.nio.file.Path;

public class EngineMain {

    public static void main(String[] args){
        FolderScanner scanner = new FolderScanner();
        String targetFolderName = "C:\\Users\\azureuser";
        Path targetPath = Path.of(targetFolderName);
        FolderScan scan = new FolderScan("src", targetFolderName, true);
        scanner.Scan(targetPath, scan);
//        scanner.PrinTree(scan, "");
    }
}
