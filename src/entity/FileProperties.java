package entity;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFileAttributes;
import java.nio.file.attribute.PosixFilePermissions;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Properties;

import static main.Lib.TRASH_PATH;
import static main.Lib.printErrorAndShow;

public class FileProperties extends File {
  private final Path path;
  PosixFileAttributes attributes;

  public FileProperties(File file) {
    super(file.toURI());
    isDirectory = isDirectory();
    path = toPath();

    try {
      attributes = Files.readAttributes(path, PosixFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
    } catch (Exception e) {
      e.printStackTrace();
      System.exit(1);
    }
  }

  public String toString() {
    return "FileProperties[" +
        "ownerPermissions=" + Arrays.toString(ownerPermissions) +
        ", groupPermissions=" + Arrays.toString(groupPermissions) +
        ", otherPermissions=" + Arrays.toString(otherPermissions) +
        ", owner=" + owner +
        ", group=" + group +
        ", size=" + size +
        ", dateTime=" + modifiedDateTime.toString() +
        ", mimeType=" + mimeType + "]";
  }

  public final boolean isDirectory;
  private char[] ownerPermissions;
  private char[] groupPermissions;
  private char[] otherPermissions;
  private String owner;
  private String group;
  private long size = -2;
  private LocalDateTime modifiedDateTime;
  private LocalDateTime creationDateTime;
  private String mimeType;
  private String trashPath;
  private File trashInfo;

  private void setPermissions() {
    try {
      String permissions = PosixFilePermissions.toString(attributes.permissions());
      ownerPermissions = permissions.substring(0, 3).toCharArray();
      groupPermissions = permissions.substring(3, 6).toCharArray();
      otherPermissions = permissions.substring(6).toCharArray();
    } catch (Exception e) {
      ownerPermissions = new char[] { '-', '-', '-' };
      groupPermissions = new char[] { '-', '-', '-' };
      otherPermissions = new char[] { '-', '-', '-' };
    }
  }

  public char[] getOwnerPermissions() {
    if (ownerPermissions == null)
      setPermissions();
    return ownerPermissions;
  }

  public char[] getGroupPermissions() {
    if (groupPermissions == null)
      setPermissions();
    return groupPermissions;
  }

  public char[] getOtherPermissions() {
    if (otherPermissions == null)
      setPermissions();
    return otherPermissions;
  }

  public String getPermissionsString() {
    return String.valueOf(getOwnerPermissions()) + String.valueOf(getGroupPermissions())
        + String.valueOf(getOtherPermissions());
  }

  public String getOctetPermissions() {
    if (ownerPermissions == null || groupPermissions == null || otherPermissions == null)
      setPermissions();

    int ownerValue = (ownerPermissions[0] == 'r' ? 4 : 0) + (ownerPermissions[1] == 'w' ? 2 : 0)
        + (ownerPermissions[2] == 'x' ? 1 : 0);
    int groupValue = (groupPermissions[0] == 'r' ? 4 : 0) + (groupPermissions[1] == 'w' ? 2 : 0)
        + (groupPermissions[2] == 'x' ? 1 : 0);
    int otherValue = (otherPermissions[0] == 'r' ? 4 : 0) + (otherPermissions[1] == 'w' ? 2 : 0)
        + (otherPermissions[2] == 'x' ? 1 : 0);
    return String.valueOf(ownerValue) + String.valueOf(groupValue) + String.valueOf(otherValue);
  }

  public String getOwner() {
    if (owner == null)
      try {
        owner = attributes.owner().getName();
      } catch (Exception e) {
        owner = "?";
      }
    return owner;
  }

  public String getGroup() {
    if (group == null)
      try {
        group = attributes.group().getName();
      } catch (Exception e) {
        group = "?";
      }
    return group;
  }

  public long getSize() {
    if (size == -2)
      try {
        if (isDirectory) {
          File[] children = listFiles();
          size = children == null ? 0 : children.length;
        } else {
          size = attributes.size();
        }
      } catch (Exception e) {
        size = -1;
      }
    return size;
  }

  public String getSizeString() {
    String sizeText = String.valueOf(getSize());

    if (isDirectory) {
      return sizeText;
    } else {
      int sizeTextLength = sizeText.length();

      if (size >= 1000000000000L)
        sizeText = sizeText.substring(0, sizeText.length() - 12) + ","
            + sizeText.substring(sizeTextLength - 12, sizeTextLength - 10) + " TB";
      else if (size >= 1000000000)
        sizeText = sizeText.substring(0, sizeText.length() - 9) + ","
            + sizeText.substring(sizeTextLength - 9, sizeTextLength - 7) + " GB";
      else if (size >= 1000000)
        sizeText = sizeText.substring(0, sizeText.length() - 6) + ","
            + sizeText.substring(sizeTextLength - 6, sizeTextLength - 4) + " MB";
      else if (size >= 1000)
        sizeText = sizeText.substring(0, sizeTextLength - 3) + ","
            + sizeText.substring(sizeTextLength - 3, sizeTextLength - 1) + " KB";
      else if (size >= 0)
        sizeText += " BI";
      else
        sizeText = "?";

      return sizeText;
    }
  }

  private void setModifiedDateTime() {
    try {
      modifiedDateTime = LocalDateTime.ofInstant(attributes.lastModifiedTime().toInstant(), ZoneId.systemDefault());
    } catch (Exception e) {
      modifiedDateTime = LocalDateTime.now().plusYears(1);
    }
  }

  public LocalDateTime getModifiedDateTime() {
    if (modifiedDateTime == null)
      setModifiedDateTime();
    return modifiedDateTime;
  }

  public String getModifiedString() {
    if (modifiedDateTime == null)
      setModifiedDateTime();

    LocalDateTime now = LocalDateTime.now();

    if (modifiedDateTime.isAfter(now)) {
      return "?";
    }

    String hour = String.valueOf(modifiedDateTime.getHour());
    String minute = String.valueOf(modifiedDateTime.getMinute());
    String day = String.valueOf(modifiedDateTime.getDayOfMonth());
    String month = String.valueOf(modifiedDateTime.getMonthValue());

    return modifiedDateTime.isAfter(now.minusDays(1))
        ? (hour.length() == 1 ? "0" + hour : hour) + ":" + (minute.length() == 1 ? "0" + minute : minute)
        : (day.length() == 1 ? "0" + day : day) + "/" + (month.length() == 1 ? "0" + month : month) +
            (modifiedDateTime.isAfter(now.minusYears(1)) ? "" : "/" + modifiedDateTime.getYear());
  }

  private void setCreationDateTime() {
    try {
      creationDateTime = LocalDateTime.ofInstant(attributes.creationTime().toInstant(), ZoneId.systemDefault());
    } catch (Exception e) {
      creationDateTime = LocalDateTime.now().plusYears(1);
    }
  }

  public LocalDateTime getCreationDateTime() {
    if (creationDateTime == null)
      setCreationDateTime();
    return creationDateTime;
  }

  public String getCreationString() {
    if (creationDateTime == null)
      setCreationDateTime();

    LocalDateTime now = LocalDateTime.now();

    if (creationDateTime.isAfter(now)) {
      return "?";
    }

    String hour = String.valueOf(creationDateTime.getHour());
    String minute = String.valueOf(creationDateTime.getMinute());
    String day = String.valueOf(creationDateTime.getDayOfMonth());
    String month = String.valueOf(creationDateTime.getMonthValue());

    return creationDateTime.isAfter(now.minusDays(1))
        ? (hour.length() == 1 ? "0" + hour : hour) + ":" + (minute.length() == 1 ? "0" + minute : minute)
        : (day.length() == 1 ? "0" + day : day) + "/" + (month.length() == 1 ? "0" + month : month) +
            (creationDateTime.isAfter(now.minusYears(1)) ? "" : "/" + creationDateTime.getYear());
  }

  public void setMimeType(String mimeType) {
    this.mimeType = mimeType;
  }

  public String getMimeType() {
    if (mimeType == null) {
      if (isDirectory) {
        mimeType = "inode/directory";
      } else {
        try {
          ProcessBuilder pb = new ProcessBuilder("file", "--mime-type", "-b", getAbsolutePath());
          Process process = pb.start();
          mimeType = new String(process.getInputStream().readAllBytes()).trim();
        } catch (Exception ex) {
          mimeType = "?";
        }
      }
    }

    return mimeType;
  }

  private void setTrash() {
    if (path.startsWith(TRASH_PATH + "files")) {
      File infoDir = new File(TRASH_PATH + "info");
      if (!infoDir.exists())
        infoDir.mkdir();

      for (File trashInfo : infoDir.listFiles()) {
        String trashInfoName = trashInfo.getName();
        if (trashInfoName.substring(0, trashInfoName.length() - 10).equals(getName())) {

          this.trashInfo = trashInfo;

          try (FileInputStream input = new FileInputStream(trashInfo)) {
            Properties trashProperties = new Properties();
            trashProperties.load(input);

            trashPath = trashProperties.getProperty("Path");
            modifiedDateTime = LocalDateTime.parse(trashProperties.getProperty("DeletionDate"));
          } catch (Exception e) {
            printErrorAndShow("Error al leer archivo '" + trashInfo.getAbsolutePath() + "'", e);
          }
          break;
        }
      }
    }
  }

  public String getTrashPath() {
    if (trashPath == null)
      setTrash();
    return trashPath;
  }

  public File getTrashInfo() {
    if (trashInfo == null)
      setTrash();
    return trashInfo;
  }
}
