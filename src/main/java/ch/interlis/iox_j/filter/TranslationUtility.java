package ch.interlis.iox_j.filter;

import java.util.Iterator;

import ch.interlis.ili2c.metamodel.AttributeDef;
import ch.interlis.ili2c.metamodel.Element;
import ch.interlis.ili2c.metamodel.ObjectType;
import ch.interlis.ili2c.metamodel.Viewable;
import ch.interlis.ili2c.metamodel.ViewableTransferElement;
import ch.interlis.iom.IomObject;
import ch.interlis.iom_j.Iom_jObject;

class TranslationUtility {
	private TranslationUtility() {}

	/** moves the values of all translated attributes and roles of the given class to a new object.
	 * The name of an attribute might be the translated name of another one. So all values
	 * must be removed from the object, before the first one is set with its translated name.
	 */
	static IomObject detachValues(IomObject iomObj, Viewable aclass) {
		Iom_jObject values=new Iom_jObject(iomObj.getobjecttag(),iomObj.getobjectoid());
		Iterator<ViewableTransferElement> iter = aclass.getAttributesAndRoles2();
		while (iter.hasNext()) {
			Element prop=(Element)iter.next().obj;
			if(prop instanceof AttributeDef && (((AttributeDef)prop).isTransient() || ((AttributeDef)prop).getDomain() instanceof ObjectType)){
				// not translated
				continue;
			}
			String name=prop.getName();
			int valuec=iomObj.getattrvaluecount(name);
			for(int valuei=0;valuei<valuec;valuei++){
				String value=iomObj.getattrprim(name,valuei);
				if(value!=null){
					values.addattrvalue(name,value);
				}else{
					IomObject structValue=iomObj.getattrobj(name,valuei);
					if(structValue!=null){
						values.addattrobj(name,structValue);
					}
				}
			}
			iomObj.setattrundefined(name);
		}
		return values;
	}
}
