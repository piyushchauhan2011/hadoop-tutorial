package com.example.hadoop;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import java.util.List;
import org.apache.hadoop.io.IntWritable;
import org.apache.hadoop.io.Text;
import org.junit.jupiter.api.Test;

class WordCountReducerTest {
  @Test
  void reducerSumsCounts() throws Exception {
    WordCount.SumReducer reducer = new WordCount.SumReducer();
    @SuppressWarnings("unchecked")
    WordCount.SumReducer.Context context = mock(WordCount.SumReducer.Context.class);

    reducer.reduce(new Text("hadoop"), List.of(new IntWritable(1), new IntWritable(2), new IntWritable(3)), context);

    verify(context).write(new Text("hadoop"), new IntWritable(6));
  }
}
