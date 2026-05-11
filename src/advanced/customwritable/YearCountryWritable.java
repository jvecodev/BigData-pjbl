package advanced.customwritable;

import org.apache.hadoop.io.WritableComparable;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Objects;

/**
 * Composite key writable for Year and Country
 * Used in Questão 8
 */
public class YearCountryWritable implements WritableComparable<YearCountryWritable> {
    private String year;
    private String country;

    public YearCountryWritable() {
        this.year = "";
        this.country = "";
    }

    public YearCountryWritable(String year, String country) {
        this.year = year;
        this.country = country;
    }

    public String getYear() {
        return year;
    }

    public void setYear(String year) {
        this.year = year;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeUTF(year);
        out.writeUTF(country);
    }

    @Override
    public void readFields(DataInput in) throws IOException {
        year = in.readUTF();
        country = in.readUTF();
    }

    @Override
    public int compareTo(YearCountryWritable other) {
        int yearCompare = this.year.compareTo(other.year);
        if (yearCompare != 0) {
            return yearCompare;
        }
        return this.country.compareTo(other.country);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        YearCountryWritable that = (YearCountryWritable) o;
        return Objects.equals(year, that.year) && Objects.equals(country, that.country);
    }

    @Override
    public int hashCode() {
        return Objects.hash(year, country);
    }

    @Override
    public String toString() {
        return year + "," + country;
    }
}
