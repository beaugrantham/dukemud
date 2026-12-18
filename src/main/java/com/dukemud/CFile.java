package com.dukemud;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;

/**
 * Minimal C stdio FILE emulation, so that code written against fopen/fgets/fgetc/
 * ungetc/feof/fseek/fputs/fprintf ports line for line. All text is ISO-8859-1 so that bytes
 * round-trip unchanged. Not a CircleMUD file.
 *
 * <p>"r"/"rb" read-only, whole file loaded into memory. "w","a", "+" backed by a RandomAccessFile
 * (byte at a time; fine for the few uses).
 */
public final class CFile {
  public static final int EOF = -1;
  public static final int SEEK_SET = 0;
  public static final int SEEK_CUR = 1;
  public static final int SEEK_END = 2;

  /** errno-style message of the last failed fopen (for "%s" of strerror(errno)). */
  public static String strerrorLast = "";

  /** Emulates chdir(): relative paths resolve against this directory ("" = process cwd). */
  public static String cwd = "";

  private static String resolve(String path) {
    if (cwd.isEmpty() || path.startsWith("/")) {
      return path;
    }
    return cwd + "/" + path;
  }

  private byte[] data; /* read-only mode */
  private int pos;
  private RandomAccessFile raf; /* other modes */
  private boolean append;
  private boolean eof;
  private int pushback = -2;

  private CFile() {}

  /** fopen(): returns null on failure (strerror_last then holds the reason). */
  /** remove(): returns 0 on success, -1 on failure (like C). */
  public static int remove(String path) {
    return new java.io.File(resolve(path)).delete() ? 0 : -1;
  }

  /** stat(path).st_size, or -1 if the file cannot be stat()ed. */
  public static long fileSize(String path) {
    java.io.File f = new java.io.File(resolve(path));
    return f.exists() ? f.length() : -1;
  }

  public static boolean exists(String path) {
    return new java.io.File(resolve(path)).exists();
  }

  public static CFile fopen(String path, String mode) {
    path = resolve(path);
    CFile f = new CFile();
    try {
      boolean plus = mode.indexOf('+') >= 0;
      char m = mode.charAt(0);
      if (m == 'r' && !plus) {
        f.data = Files.readAllBytes(Paths.get(path));
        if (Files.isDirectory(Paths.get(path))) {
          throw new IOException("Is a directory");
        }
      } else if (m == 'r') {
        if (!Files.exists(Paths.get(path))) {
          throw new NoSuchFileException(path);
        }
        f.raf = new RandomAccessFile(path, "rw");
      } else if (m == 'w') {
        f.raf = new RandomAccessFile(path, "rw");
        f.raf.setLength(0);
      } else if (m == 'a') {
        f.raf = new RandomAccessFile(path, "rw");
        f.raf.seek(f.raf.length());
        f.append = true;
      } else {
        throw new IOException("Invalid argument");
      }
      return f;
    } catch (NoSuchFileException e) {
      strerrorLast = "No such file or directory";
    } catch (AccessDeniedException e) {
      strerrorLast = "Permission denied";
    } catch (FileNotFoundException e) {
      strerrorLast =
          e.getMessage() != null && e.getMessage().contains("Permission")
              ? "Permission denied"
              : "No such file or directory";
    } catch (IOException e) {
      strerrorLast = e.getMessage() == null ? "Input/output error" : e.getMessage();
    }
    return null;
  }

  /** Opens an in-memory read-only file (used by tests). */
  public static CFile fopenBytes(byte[] bytes) {
    CFile f = new CFile();
    f.data = bytes;
    return f;
  }

  public int fgetc() {
    if (pushback != -2) {
      int c = pushback;
      pushback = -2;
      return c;
    }
    try {
      if (data != null) {
        if (pos >= data.length) {
          eof = true;
          return EOF;
        }
        return data[pos++] & 0xFF;
      }
      int c = raf.read();
      if (c < 0) {
        eof = true;
        return EOF;
      }
      return c;
    } catch (IOException e) {
      eof = true;
      return EOF;
    }
  }

  public int ungetc(int c) {
    if (c == EOF) {
      return EOF;
    }
    eof = false;
    pushback = c & 0xFF;
    return c;
  }

  /**
   * fgets(buf, size, fl): at most size-1 chars, stopping after a newline; null at EOF with nothing
   * read.
   */
  public String fgets(int size) {
    StringBuilder sb = new StringBuilder();
    while (sb.length() < size - 1) {
      int c = fgetc();
      if (c == EOF) {
        break;
      }
      sb.append((char) c);
      if (c == '\n') {
        break;
      }
    }
    return sb.length() == 0 ? null : sb.toString();
  }

  /** feof(): true only after a read hit end of file. */
  public boolean feof() {
    return eof;
  }

  public long ftell() {
    try {
      long p = data != null ? pos : raf.getFilePointer();
      return pushback != -2 ? p - 1 : p;
    } catch (IOException e) {
      return -1;
    }
  }

  public int fseek(long off, int whence) {
    try {
      long len = data != null ? data.length : raf.length();
      long cur = data != null ? pos : raf.getFilePointer();
      if (pushback != -2) {
        cur--;
      }
      long t = whence == SEEK_SET ? off : whence == SEEK_CUR ? cur + off : len + off;
      if (t < 0) {
        return -1;
      }
      pushback = -2;
      eof = false;
      if (data != null) {
        pos = (int) Math.min(t, data.length);
      } else {
        raf.seek(t);
      }
      return 0;
    } catch (IOException e) {
      return -1;
    }
  }

  public void rewind() {
    fseek(0, SEEK_SET);
  }

  public int fputs(String s) {
    try {
      if (raf == null) {
        return EOF;
      }
      if (append) {
        raf.seek(raf.length());
      }
      raf.write(s.getBytes(StandardCharsets.ISO_8859_1));
      return 0;
    } catch (IOException e) {
      return EOF;
    }
  }

  public int fputc(int c) {
    return fputs(String.valueOf((char) (c & 0xFF))) == 0 ? c & 0xFF : EOF;
  }

  public int fprintf(String fmt, Object... args) {
    String s = Printf.format(fmt, args);
    return fputs(s) == 0 ? s.length() : -1;
  }

  public int fwrite(byte[] b, int off, int len) {
    try {
      if (raf == null) {
        return 0;
      }
      if (append) {
        raf.seek(raf.length());
      }
      raf.write(b, off, len);
      return len;
    } catch (IOException e) {
      return 0;
    }
  }

  public int fread(byte[] b, int off, int len) {
    int n = 0;
    while (n < len) {
      int c = fgetc();
      if (c == EOF) {
        break;
      }
      b[off + n++] = (byte) c;
    }
    return n;
  }

  /** fscanf(fl, fmt, ...): see Scanf. Returns the Result (count == fscanf's return value). */
  public Scanf.Result fscanf(String fmt) {
    return Scanf.scan(
        new Scanf.Source() {
          public int get() {
            return fgetc();
          }

          public void unget(int c) {
            if (c != EOF) {
              ungetc(c);
            }
          }
        },
        fmt);
  }

  public int fflush() {
    return 0;
  }

  public int fclose() {
    try {
      if (raf != null) {
        raf.close();
      }
    } catch (IOException e) {
      return EOF;
    }
    return 0;
  }
}
