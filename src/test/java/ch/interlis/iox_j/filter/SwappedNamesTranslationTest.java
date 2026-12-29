package ch.interlis.iox_j.filter;

import static org.junit.Assert.assertEquals;

import java.util.Collections;

import org.junit.Before;
import org.junit.Test;

import ch.ehi.basics.settings.Settings;
import ch.interlis.ili2c.metamodel.TransferDescription;
import ch.interlis.iom.IomObject;
import ch.interlis.iom_j.Iom_jObject;
import ch.interlis.iox_j.ObjectEvent;
import ch.interlis.iox_j.StartBasketEvent;
import ch.interlis.iox_j.StartTransferEvent;
import ch.interlis.iox_j.validator.ValidatorTestHelper;

/** The name of an attribute (or role) in the translated model is the name of another attribute in the origin model.
 */
public class SwappedNamesTranslationTest {
	private static final String TOPIC_A="SwappedNamesA.TopicA";
	private static final String TOPIC_B="SwappedNamesB.TopicB";
	private TransferDescription td=null;

	@Before
	public void setUp() throws Exception {
		td=ValidatorTestHelper.compileIliFile("src/test/data/filter/swappedNames.ili");
	}

	@Test
	public void allValues_toOrigin() throws Exception {
		assertAllValuesA(translate(new TranslateToOrigin(td, new Settings()),TOPIC_B,createAllValuesB()));
	}
	@Test
	public void allValues_toTranslation() throws Exception {
		assertAllValuesB(translate(new TranslateToTranslation(td, new Settings()),TOPIC_B,createAllValuesA()));
	}
	@Test
	public void allValues_toBaseModel() throws Exception {
		assertAllValuesB(translate(reduceTo("SwappedNamesB"),TOPIC_A,createAllValuesA()));
	}
	@Test
	public void oneValue_toOrigin() throws Exception {
		IomObject destObj=translate(new TranslateToOrigin(td, new Settings()),TOPIC_B,createOneValueB());
		assertEquals("SwappedNamesA.TopicA.ClassA oid o1 {name1 a1, role1 -> t1 REF {}}",destObj.toString());
	}
	@Test
	public void oneValue_toTranslation() throws Exception {
		IomObject destObj=translate(new TranslateToTranslation(td, new Settings()),TOPIC_B,createOneValueA());
		assertEquals("SwappedNamesB.TopicB.ClassB oid o1 {name2 a1, role2 -> t1 REF {}}",destObj.toString());
	}
	@Test
	public void oneValue_toBaseModel() throws Exception {
		IomObject destObj=translate(reduceTo("SwappedNamesB"),TOPIC_A,createOneValueA());
		assertEquals("SwappedNamesB.TopicB.ClassB oid o1 {name2 a1, role2 -> t1 REF {}}",destObj.toString());
	}

	private ReduceToBaseModel reduceTo(String modelName) {
		return new ReduceToBaseModel(Collections.singletonList((ch.interlis.ili2c.metamodel.Model)td.getElement(modelName)),td,new Settings());
	}
	private IomObject translate(IoxFilter filter,String topic,IomObject iomObj) throws Exception {
		filter.filter(new StartTransferEvent());
		filter.filter(new StartBasketEvent(topic,"b1"));
		return ((ObjectEvent)filter.filter(new ObjectEvent(iomObj))).getIomObject();
	}

	private IomObject createOneValueA() {
		return createObject("SwappedNamesA.TopicA.ClassA","name1","role1");
	}
	private IomObject createOneValueB() {
		return createObject("SwappedNamesB.TopicB.ClassB","name2","role2");
	}
	private IomObject createObject(String tag,String attrName,String roleName) {
		IomObject iomObj=new Iom_jObject(tag,"o1");
		iomObj.setattrvalue(attrName,"a1");
		iomObj.addattrobj(roleName,"REF").setobjectrefoid("t1");
		return iomObj;
	}
	private IomObject createAllValuesA() {
		IomObject iomObj=createOneValueA();
		iomObj.setattrvalue("name2","a2");
		iomObj.addattrobj("role2","REF").setobjectrefoid("t2");
		addStruct(iomObj,"name3","SwappedNamesA.StructA","name1","a3");
		addStruct(iomObj,"name4","SwappedNamesA.StructA","name1","a4");
		return iomObj;
	}
	private IomObject createAllValuesB() {
		IomObject iomObj=createOneValueB();
		iomObj.setattrvalue("name1","a2");
		iomObj.addattrobj("role1","REF").setobjectrefoid("t2");
		addStruct(iomObj,"name4","SwappedNamesB.StructB","name2","a3");
		addStruct(iomObj,"name3","SwappedNamesB.StructB","name2","a4");
		return iomObj;
	}
	private void addStruct(IomObject iomObj,String attrName,String structName,String structAttrName,String value) {
		iomObj.addattrobj(attrName,structName).setattrvalue(structAttrName,value);
	}
	private void assertAllValuesA(IomObject iomObj) {
		assertEquals("SwappedNamesA.TopicA.ClassA oid o1 {name1 a1, name2 a2, name3 SwappedNamesA.StructA {name1 a3}, name4 SwappedNamesA.StructA {name1 a4}, role1 -> t1 REF {}, role2 -> t2 REF {}}",iomObj.toString());
	}
	private void assertAllValuesB(IomObject iomObj) {
		assertEquals("SwappedNamesB.TopicB.ClassB oid o1 {name1 a2, name2 a1, name3 SwappedNamesB.StructB {name2 a4}, name4 SwappedNamesB.StructB {name2 a3}, role1 -> t2 REF {}, role2 -> t1 REF {}}",iomObj.toString());
	}
}
