package com.example.sportsvenuebooking.presenter;

import com.example.sportsvenuebooking.contract.BaseView;

public abstract class BasePresenter<V extends BaseView> {
    protected V view;

    public void attachView(V view) {
        this.view = view;
    }

    public void detachView() {
        this.view = null;
    }

    protected boolean isViewAttached() {
        return view != null;
    }
}
