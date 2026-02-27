package com.example.hadoop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FSDataOutputStream;
import org.apache.hadoop.fs.FileStatus;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.hdfs.MiniDFSCluster;
import org.apache.hadoop.mapreduce.Job;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MiniClusterSmokeTest {
  private MiniDFSCluster cluster;
  private FileSystem fileSystem;

  @BeforeEach
  void setUp() throws Exception {
    Configuration conf = new Configuration();
    conf.set(MiniDFSCluster.HDFS_MINIDFS_BASEDIR, "target/minidfs");
    conf.set("mapreduce.framework.name", "local");
    conf.set("mapreduce.jobtracker.address", "local");

    cluster = new MiniDFSCluster.Builder(conf).numDataNodes(1).build();
    cluster.waitClusterUp();

    fileSystem = cluster.getFileSystem();
  }

  @AfterEach
  void tearDown() throws Exception {
    if (fileSystem != null) {
      fileSystem.close();
    }
    if (cluster != null) {
      cluster.shutdown();
    }
  }

  @Test
  void wordCountRunsAgainstMiniDfs() throws Exception {
    Path input = new Path("/tmp/input.txt");
    Path output = new Path("/tmp/output");

    try (FSDataOutputStream os = fileSystem.create(input, true)) {
      os.write("hadoop tutorial hadoop\n".getBytes(StandardCharsets.UTF_8));
    }

    Configuration jobConf = cluster.getConfiguration(0);
    jobConf.set("mapreduce.framework.name", "local");
    Job job = WordCount.createJob(jobConf, input, output);

    assertTrue(job.waitForCompletion(true));
    assertTrue(fileSystem.exists(new Path(output, "part-r-00000")));

    List<String> lines = new ArrayList<>();
    try (BufferedReader reader =
        new BufferedReader(
            new InputStreamReader(
                fileSystem.open(new Path(output, "part-r-00000")), StandardCharsets.UTF_8))) {
      String line;
      while ((line = reader.readLine()) != null) {
        lines.add(line);
      }
    }

    assertEquals(2, lines.size());
    assertTrue(lines.stream().anyMatch(l -> l.contains("hadoop") && l.endsWith("2")));
    assertTrue(lines.stream().anyMatch(l -> l.contains("tutorial") && l.endsWith("1")));

    FileStatus[] status = fileSystem.listStatus(output);
    assertTrue(status.length > 0);
  }
}
