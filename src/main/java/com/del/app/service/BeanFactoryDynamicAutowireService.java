package com.del.app.service;

import org.springframework.beans.factory.BeanFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BeanFactoryDynamicAutowireService {
	private final BeanFactory beanFactory;

	@Autowired
	public BeanFactoryDynamicAutowireService(BeanFactory beanFactory) {
		this.beanFactory = beanFactory;
	}

	public <T> T getBean(Class<T> requiredType) {
		T service = beanFactory.getBean(requiredType);		
		return service;
	}
}