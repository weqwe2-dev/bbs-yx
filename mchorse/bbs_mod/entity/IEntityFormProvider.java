package mchorse.bbs_mod.entity;

import mchorse.bbs_mod.forms.forms.Form;

public interface IEntityFormProvider {
   int getEntityId();

   Form getForm();

   void setForm(Form var1);
}
