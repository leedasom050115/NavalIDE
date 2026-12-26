package navalide;
import java.util.*;
interface RuntimeValue { }
final class BooleanValue implements RuntimeValue {
  private final boolean value;
  BooleanValue(boolean value){this.value=value;}
  boolean value(){return value;}
}
final class VectorValue implements RuntimeValue {
  private final List<Double> numbers;
  VectorValue(List<Double> numbers){this.numbers=Compat.copyList(numbers);}
  List<Double> numbers(){return numbers;}
}
final class MatrixValue implements RuntimeValue {
  private final List<List<Double>> rows;
  MatrixValue(List<List<Double>> rows){
    List<List<Double>> copy=new ArrayList<List<Double>>();
    for(List<Double> row:rows)copy.add(Compat.copyList(row));
    this.rows=Compat.copyList(copy);
    if(this.rows.isEmpty()||this.rows.get(0).isEmpty())throw new IllegalArgumentException("\uD589\uB82C\uC740 \uBE44\uC5B4 \uC788\uC744 \uC218 \uC5C6\uC2B5\uB2C8\uB2E4.");
    int count=this.rows.get(0).size();
    for(List<Double> row:this.rows)if(row.size()!=count)throw new IllegalArgumentException("\uD589\uB82C\uC758 \uAC01 \uD589\uC740 \uC5F4 \uAC1C\uC218\uAC00 \uAC19\uC544\uC57C \uD569\uB2C8\uB2E4.");
  }
  List<List<Double>> rows(){return rows;}
  int rowCount(){return rows.size();}
  int columnCount(){return rows.get(0).size();}
}
