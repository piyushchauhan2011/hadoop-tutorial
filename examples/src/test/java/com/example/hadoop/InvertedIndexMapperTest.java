package com.example.hadoop;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.lib.input.FileSplit;
import org.junit.jupiter.api.Test;

class InvertedIndexMapperTest {
  @Test
  void mapperEmitsWordToFileNamePairs() throws Exception {
    InvertedIndex.IndexMapper mapper = new InvertedIndex.IndexMapper();
    @SuppressWarnings("unchecked")
    InvertedIndex.IndexMapper.Context context = mock(InvertedIndex.IndexMapper.Context.class);
    FileSplit fileSplit = new FileSplit(new Path("/tmp/book.txt"), 0, 100, new String[0]);

    when(context.getInputSplit()).thenReturn(fileSplit);

    mapper.map(new LongWritable(0), new Text("Hadoop map"), context);

    verify(context).write(new Text("hadoop"), new Text("book.txt"));
    verify(context).write(new Text("map"), new Text("book.txt"));
  }
}
