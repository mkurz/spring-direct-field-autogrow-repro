package example;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.InvalidPropertyException;
import org.springframework.beans.MutablePropertyValues;
import org.springframework.validation.DataBinder;

class DirectFieldAutoGrowLimitTests {

  /**
   * Index 255 is within Spring's default auto-grow collection limit of 256, so both binding modes
   * should grow the list and bind the nested value.
   */
  @Test
  void beanPropertyAccessBindsLastIndexWithinDefaultAutoGrowCollectionLimit() {
    BeanPropertyForm target = new BeanPropertyForm();
    DataBinder binder = new DataBinder(target);

    bindIndex(binder, 255);

    assertThat(target.getItems()).hasSize(256);
    assertThat(target.getItems().get(255).getName()).isEqualTo("bound");
  }

  @Test
  void directFieldAccessBindsLastIndexWithinDefaultAutoGrowCollectionLimit() {
    DirectFieldForm target = new DirectFieldForm();
    DataBinder binder = new DataBinder(target);
    binder.initDirectFieldAccess();

    bindIndex(binder, 255);

    assertThat(target.items).hasSize(256);
    assertThat(target.items.get(255).getName()).isEqualTo("bound");
  }

  /**
   * Index 256 is just outside Spring's default auto-grow collection limit. Bean-property binding
   * rejects it, but direct-field binding currently does not, which is the bug this reproducer
   * demonstrates.
   */
  @Test
  void beanPropertyAccessHonorsDefaultAutoGrowCollectionLimit() {
    DataBinder binder = new DataBinder(new BeanPropertyForm());

    assertThatThrownBy(() -> bindIndex(binder, 256))
        .isInstanceOf(InvalidPropertyException.class)
        .hasMessageContaining("Invalid property 'items[256]'");
  }

  @Test
  void directFieldAccessShouldHonorDefaultAutoGrowCollectionLimitToo() {
    DataBinder binder = new DataBinder(new DirectFieldForm());
    binder.initDirectFieldAccess();

    assertThatThrownBy(() -> bindIndex(binder, 256))
        .isInstanceOf(InvalidPropertyException.class)
        .hasMessageContaining("Invalid property 'items[256]'");
  }

  private static void bindIndex(DataBinder binder, int index) {
    MutablePropertyValues values = new MutablePropertyValues();
    values.add("items[" + index + "].name", "bound");
    binder.bind(values);
  }

  static final class BeanPropertyForm {
    private List<Item> items;

    public List<Item> getItems() {
      return items;
    }

    public void setItems(List<Item> items) {
      this.items = items;
    }
  }

  static final class DirectFieldForm {
    public List<Item> items;
  }

  static final class Item {
    private String name;

    public String getName() {
      return name;
    }

    public void setName(String name) {
      this.name = name;
    }
  }
}
