package com.example.hadoop;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.junit.jupiter.api.Test;

class WordCountMapperTest {
  @Test
  void mapperEmitsOneForEachToken() throws Exception {
    WordCount.TokenizerMapper mapper = new WordCount.TokenizerMapper();
    @SuppressWarnings("unchecked")
    WordCount.TokenizerMapper.Context context = mock(WordCount.TokenizerMapper.Context.class);

    mapper.map(new LongWritable(0), new Text("Hadoop hadoop map"), context);

    verify(context, times(2)).write(new Text("hadoop"), new IntWritable(1));
    verify(context).write(new Text("map"), new IntWritable(1));
  }
}
