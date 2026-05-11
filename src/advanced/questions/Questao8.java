package advanced.questions;

import advanced.customwritable.ComparableMinMaxWritable;
import advanced.customwritable.YearCountryWritable;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.Job;
import org.apache.hadoop.mapreduce.Mapper;
import org.apache.hadoop.mapreduce.Reducer;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.GenericOptionsParser;
import org.apache.log4j.BasicConfigurator;

import java.io.IOException;

public class Questao8 {

    public static void main(String[] args) throws Exception {
        BasicConfigurator.configure();

        Configuration c = new Configuration();
        String[] files = new GenericOptionsParser(c, args).getRemainingArgs();

        Path input = new Path(files[0]);
        Path output = new Path(files[1]);

        Job j = new Job(c, "questao8");
        j.setJarByClass(Questao8.class);
        
        j.setMapperClass(Questao8Mapper.class);
        j.setCombinerClass(Questao8Combiner.class);
        j.setReducerClass(Questao8Reducer.class);
        
        j.setOutputKeyClass(YearCountryWritable.class);
        j.setOutputValueClass(ComparableMinMaxWritable.class);

        FileInputFormat.addInputPath(j, input);
        FileOutputFormat.setOutputPath(j, output);

        System.exit(j.waitForCompletion(true) ? 0 : 1);
    }

    public static class Questao8Mapper extends Mapper<LongWritable, Text, YearCountryWritable, ComparableMinMaxWritable> {
        private YearCountryWritable yearCountry = new YearCountryWritable();
        private ComparableMinMaxWritable minMax = new ComparableMinMaxWritable();

        public void map(LongWritable key, Text value, Context context) 
                throws IOException, InterruptedException {
            String line = value.toString();
            
            // Skip header
            if (line.contains("Country")) {
                return;
            }

            String[] fields = line.split(";");
            
            // Check fields: Country(0), Year(1), Amount(8)
            if (fields.length > 8) {
                String country = fields[0].trim();
                String yearStr = fields[1].trim();
                String amountStr = fields[8].trim();
                
                // Check for valid data
                if (!country.isEmpty() && !yearStr.isEmpty() && !amountStr.isEmpty()) {
                    try {
                        long amount = (long) Double.parseDouble(amountStr);
                        yearCountry.setYear(yearStr);
                        yearCountry.setCountry(country);
                        minMax.setMinAmount(amount);
                        minMax.setMaxAmount(amount);
                        context.write(yearCountry, minMax);
                    } catch (NumberFormatException e) {
                        // Skip records with invalid amount data
                    }
                }
            }
        }
    }

    public static class Questao8Combiner extends Reducer<YearCountryWritable, ComparableMinMaxWritable, YearCountryWritable, ComparableMinMaxWritable> {
        private ComparableMinMaxWritable result = new ComparableMinMaxWritable();

        public void reduce(YearCountryWritable key, Iterable<ComparableMinMaxWritable> values, Context context) 
                throws IOException, InterruptedException {
            long minAmount = Long.MAX_VALUE;
            long maxAmount = Long.MIN_VALUE;
            
            for (ComparableMinMaxWritable val : values) {
                if (val.getMinAmount() < minAmount) {
                    minAmount = val.getMinAmount();
                }
                if (val.getMaxAmount() > maxAmount) {
                    maxAmount = val.getMaxAmount();
                }
            }
            
            result.setMinAmount(minAmount);
            result.setMaxAmount(maxAmount);
            context.write(key, result);
        }
    }

    public static class Questao8Reducer extends Reducer<YearCountryWritable, ComparableMinMaxWritable, YearCountryWritable, ComparableMinMaxWritable> {
        private ComparableMinMaxWritable result = new ComparableMinMaxWritable();

        public void reduce(YearCountryWritable key, Iterable<ComparableMinMaxWritable> values, Context context) 
                throws IOException, InterruptedException {
            long minAmount = Long.MAX_VALUE;
            long maxAmount = Long.MIN_VALUE;
            
            for (ComparableMinMaxWritable val : values) {
                if (val.getMinAmount() < minAmount) {
                    minAmount = val.getMinAmount();
                }
                if (val.getMaxAmount() > maxAmount) {
                    maxAmount = val.getMaxAmount();
                }
            }
            
            result.setMinAmount(minAmount);
            result.setMaxAmount(maxAmount);
            context.write(key, result);
        }
    }
}
