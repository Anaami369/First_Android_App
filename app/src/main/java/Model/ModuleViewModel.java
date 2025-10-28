package Model;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import uk.ac.aston.cs3mdd.final_1.MyApplication;

public class ModuleViewModel extends ViewModel {

    private MutableLiveData<Module> currentModule;

    public ModuleViewModel() {
        super();
        currentModule = new MutableLiveData<>();
        setModuleData(); // only for dummy data
    }

    public LiveData<Module> getCurrentModule() {
        return currentModule;
    }

    private void setModuleData() {
        currentModule.setValue(DataSource.getInstance(MyApplication.getAppContext()).getRealModule());
    }

    public void setCurrentModuleTitle(String newTitle) {
        Module m = currentModule.getValue();
        if (m != null) {
            m.setTitle(newTitle);
            currentModule.setValue(m);
        }
    }
}

