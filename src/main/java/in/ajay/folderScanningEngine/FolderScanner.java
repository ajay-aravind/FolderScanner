package in.ajay.folderScanningEngine;

import java.io.IOException;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FolderScanner {

    public void PrinTree(FolderScan rootFolderScan, String prefix){
        IO.println(prefix + rootFolderScan.name +":"+rootFolderScan.TotalSize+":"+rootFolderScan.percentageOfTotalSize+"%");

        prefix = prefix + "\t";
        for(var entry: rootFolderScan.subFolderScanList){
            if(entry.subFolderScanList.isEmpty()){
                IO.println(prefix + entry.name + ":" + entry.TotalSize+":"+entry.percentageOfTotalSize+"%");
            }else {
                PrinTree(entry, prefix);
            }
        }
    }

    public void Scan(Path targetPath, FolderScan rootFolderScan){
      if(Files.isDirectory(targetPath)){

          try(var entries = Files.newDirectoryStream(targetPath)){
            for(var entry: entries){
                if(Files.exists(entry)){
                    if(Files.isDirectory(entry)){
                        FolderScan subFolderScan = new FolderScan(entry.getFileName().toString(), entry.toAbsolutePath().toString(), false);
                        rootFolderScan.subFolderScanList.add(subFolderScan);
                        Scan(entry, subFolderScan);
                    }
                    else if(Files.isSymbolicLink(entry) || Files.isRegularFile(entry)){
                        FolderScan subFolderScan = new FolderScan(entry.getFileName().toString(), entry.toAbsolutePath().toString(), true);
                        subFolderScan.setTotalSize(Files.size(entry));
                        rootFolderScan.subFolderScanList.add(subFolderScan);
                    }
                }
            }
          }
          catch(AccessDeniedException ex){
              IO.println("Access Denied error while scanning path: "+targetPath+". Error:"+ex.getMessage());
          }
          catch(IOException ex){
              IO.println("IO error while scanning path: "+targetPath+". Error:"+ex.getMessage());
          }
          rootFolderScan.calculateTotalSize();
      }
      else{
          try {
              rootFolderScan.setTotalSize(Files.size(targetPath));
          } catch (IOException e) {
              IO.println("Error while scanning path: "+targetPath+". Error:"+e.getMessage());
          }
      }
    }
}
