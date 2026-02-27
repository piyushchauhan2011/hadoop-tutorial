package com.example.hadoop;

import java.io.IOException;
import java.util.Set;
import java.util.TreeSet;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.input.FileSplit;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;

public class InvertedIndex {
  public static class IndexMapper extends Mapper<LongWritable, Text, Text, Text> {
    @Override
    protected void map(LongWritable key, Text value, Context context)
        throws IOException, InterruptedException {
      FileSplit split = (FileSplit) context.getInputSplit();
      String fileName = split.getPath().getName();

      for (String token : WordCount.tokenize(value.toString())) {
        context.write(new Text(token), new Text(fileName));
      }
    }
  }

  public static class IndexReducer extends Reducer<Text, Text, Text, Text> {
    @Override
    protected void reduce(Text key, Iterable<Text> values, Context context)
        throws IOException, InterruptedException {
      Set<String> uniqueDocs = new TreeSet<>();
      for (Text value : values) {
        uniqueDocs.add(value.toString());
      }
      context.write(key, new Text(String.join(",", uniqueDocs)));
    }
  }

  public static Job createJob(Configuration configuration, Path input, Path output) throws IOException {
    Job job = Job.getInstance(configuration, "inverted-index");
    job.setJarByClass(InvertedIndex.class);
    job.setMapperClass(IndexMapper.class);
    job.setReducerClass(IndexReducer.class);
    job.setOutputKeyClass(Text.class);
    job.setOutputValueClass(Text.class);
    FileInputFormat.addInputPath(job, input);
    FileOutputFormat.setOutputPath(job, output);
    return job;
  }

  public static void main(String[] args) throws Exception {
    if (args.length != 2) {
      throw new IllegalArgumentException("Usage: InvertedIndex <input-path> <output-path>");
    }

    Job job = createJob(new Configuration(), new Path(args[0]), new Path(args[1]));
    System.exit(job.waitForCompletion(true) ? 0 : 1);
  }
}
