import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.AnnotatedParameterizedType;

import java.util.ArrayList;
import java.util.List;

import lombok.Getter;

@Target(ElementType.TYPE_USE)
@Retention(RetentionPolicy.RUNTIME)
@interface TypeUseAnnotation {}

class TypeUseGenericsInGetter {
	@Getter private List<@TypeUseAnnotation String> items = new ArrayList<@TypeUseAnnotation String>();
	public static void main(String[] args) throws Exception {
		var fieldType = (AnnotatedParameterizedType) TypeUseGenericsInGetter.class.getDeclaredField("items").getAnnotatedType();
		var getterType = (AnnotatedParameterizedType) TypeUseGenericsInGetter.class.getMethod("getItems").getAnnotatedReturnType();
		assert fieldType.getAnnotatedActualTypeArguments().length == 1: "The field lost its generics info";
		assert fieldType.getAnnotatedActualTypeArguments()[0].isAnnotationPresent(Valid.class): "The @Valid annotation disappeared from the field definition";
		assert getterType.getAnnotatedActualTypeArguments().length == 1: "The generated getter's return type lost its generics info";
		assert getterType.getAnnotatedActualTypeArguments()[0].isAnnotationPresent(Valid.class): "The @Valid annotation disappeared from the generated getter's return type";
	}
}
