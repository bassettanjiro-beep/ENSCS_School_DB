import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;

/** Run with "java PackageProject.java 4" from the repository root. */
public final class PackageProject {
    private static void addSources(List<Path> files,String directory,String pattern) throws IOException {
        try(DirectoryStream<Path> entries=Files.newDirectoryStream(Path.of(directory),pattern)) {
            for(Path file:entries) if(Files.isRegularFile(file,LinkOption.NOFOLLOW_LINKS))files.add(file);
        }
    }
    public static void main(String[] args) throws IOException {
        String group=args.length==0?"X":args[0];
        if(args.length>1 || !group.matches("[0-9]+|X"))
            throw new IllegalArgumentException("Supply a numeric group number or X.");
        List<Path> files=new ArrayList<>();
        for(String name:List.of("README.md","schema.sql","seed.sql","queries.sql","security_roles.sql",
                "run.sh","demo.sh","PackageProject.java","docs/ENSCS_Report.pdf","docs/DEFENSE.md",
                "docs/report.tex","docs/erd.tex","tests/headless.sh","tests/check.sql","tests/transactions.sql"))
            files.add(Path.of(name));
        for(String source:List.of("gui/enscs","gui/enscs/ui","tests/enscs"))addSources(files,source,"*.java");
        for(String screen:List.of("login","overview","students","grades","results","dashboard"))
            files.add(Path.of("docs",screen+".png"));
        Collections.sort(files);
        Path target=Path.of("Group"+group+"_Topic1_DB.zip");
        Path temp=Files.createTempFile(Path.of("."),"submission-",".tmp");
        try {
            try(ZipOutputStream zip=new ZipOutputStream(Files.newOutputStream(temp))) {
                for(Path file:files) {
                    zip.putNextEntry(new ZipEntry(file.toString().replace(File.separatorChar,'/')));
                    Files.copy(file,zip);
                    zip.closeEntry();
                }
            }
            try(ZipInputStream zip=new ZipInputStream(Files.newInputStream(temp))) {
                int count=0;
                while(zip.getNextEntry()!=null) {
                    zip.transferTo(OutputStream.nullOutputStream()); // Verify CRC as we read each entry.
                    count++;
                }
                if(count!=files.size())throw new IOException("Incomplete archive");
            }
            Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);
            System.out.println(target.toAbsolutePath());
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
