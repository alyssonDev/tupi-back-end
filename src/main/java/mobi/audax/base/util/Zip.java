package mobi.audax.base.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Enumeration;
import java.util.Stack;
import java.util.zip.ZipEntry;
import java.util.zip.ZipException;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;
import org.apache.commons.io.IOUtils;

public class Zip {

    public void zip(File[] files, File outputFile) throws IOException {
        if (files != null && files.length > 0) {
            try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(outputFile))) {
                Stack<File> parentDirs = new Stack<>();
                zipFiles(parentDirs, files, out);
            }
        }
    }

    private void zipFiles(Stack<File> parentDirs, File[] files, ZipOutputStream zout) throws IOException {
        for (File file : files) {
            if (file.isDirectory()) {
                parentDirs.push(file);
                zipFiles(parentDirs, file.listFiles(), zout);
                parentDirs.pop();
            } else {
                try (FileInputStream in = new FileInputStream(file); zout) {
                    byte[] bytes = IOUtils.toByteArray(in);
                    String path = "";
                    for (File parentDir : parentDirs) {
                        path += parentDir.getName() + "/";
                    }

                    ZipEntry zipEntry = new ZipEntry(path + file.getName());
                    zipEntry.setSize(bytes.length);
                    zipEntry.setMethod(ZipEntry.DEFLATED);
                    
                    zout.setMethod(ZipOutputStream.DEFLATED);
                    zout.putNextEntry(zipEntry);
                    zout.write(bytes);
                    zout.closeEntry();
                }
            }
        }
    }

    public void unzip(File zipFile, File dir) throws IOException {
        ZipFile zip = null;
        File arquivo = null;
        InputStream is = null;
        OutputStream os = null;
        byte[] buffer = new byte[1024];

        try {
            if (!dir.exists()) {
                dir.mkdirs();
            }
            if (!dir.exists() || !dir.isDirectory()) {
                throw new IOException("O diretório " + dir.getName() + " não é um diretório válido");
            }

            zip = new ZipFile(zipFile);
            Enumeration e = zip.entries();
            while (e.hasMoreElements()) {
                ZipEntry entrada = (ZipEntry) e.nextElement();
                arquivo = new File(dir, entrada.getName());
                if (entrada.isDirectory() && !arquivo.exists()) {
                    arquivo.mkdirs();
                    continue;
                }
                if (!arquivo.getParentFile().exists()) {
                    arquivo.getParentFile().mkdirs();
                }
                try {
                    is = zip.getInputStream(entrada);
                    os = new FileOutputStream(arquivo);
                    int bytesLidos = 0;
                    if (is == null) {
                        throw new ZipException("Erro ao ler GenerateSwagger entrada do zip: " + entrada.getName());
                    }
                    while ((bytesLidos = is.read(buffer)) > 0) {
                        os.write(buffer, 0, bytesLidos);
                    }
                } finally {
                    if (is != null) {
                        try {
                            is.close();
                        } catch (Exception ex) {
                        }
                    }
                    if (os != null) {
                        try {
                            os.close();
                        } catch (Exception ex) {
                        }
                    }
                }
            }
        } finally {
            if (zip != null) {
                try {
                    zip.close();
                } catch (Exception e) {
                }
            }
        }
    }
}
