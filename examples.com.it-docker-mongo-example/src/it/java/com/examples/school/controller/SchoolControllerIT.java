package com.examples.school.controller;


import static org.mockito.Mockito.verify;
import com.mongodb.ServerAddress;


import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static java.util.Arrays.asList;

import com.examples.school.model.Student;
import com.examples.school.repository.StudentRepository;
import com.examples.school.repository.mongo.StudentMongoRepository;
import com.examples.school.view.StudentView;
import com.mongodb.MongoClient;

public class SchoolControllerIT {
	
	public static final String SCHOOL_DB_NAME = "school";
	public static final String STUDENT_COLLECTION_NAME = "student";

	@Mock
	private StudentView studentView;

	private StudentRepository studentRepository;

	private SchoolController schoolController;

	private AutoCloseable closeable;

	private static int mongoPort =
			Integer.parseInt(System.getProperty("mongo.port", "27017"));

	@Before
	public void setup() {
		closeable = MockitoAnnotations.openMocks(this);
		studentRepository = new StudentMongoRepository(new MongoClient(
								new ServerAddress("localhost", mongoPort)), SCHOOL_DB_NAME, STUDENT_COLLECTION_NAME);
		for (Student student : studentRepository.findAll()) {
			studentRepository.delete(student.getId());
		}
		schoolController = new SchoolController(studentView, studentRepository);
	}

	@After
	public void releaseMocks() throws Exception {
		closeable.close();
	}
	
	@Test
	public void testAllStudents() {
		Student student = new Student("1", "test");
		studentRepository.save(student);
		schoolController.allStudents();
		verify(studentView).showAllStudents(asList(student));
	}

	@Test
	public void testNewStudent() {
		Student student = new Student("1", "test");
		schoolController.newStudent(student);
		verify(studentView).studentAdded(student);
	}
	
	@Test
	public void testDeleteStudent() {
		Student student = new Student("1", "test");
		studentRepository.save(student);
		schoolController.deleteStudent(student);
		verify(studentView).studentRemoved(student);
	}
	
}
