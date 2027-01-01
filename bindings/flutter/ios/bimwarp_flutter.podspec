Pod::Spec.new do |s|
  s.name             = 'bimwarp_flutter'
  s.version          = '1.2.3'
  s.summary          = 'Bimwarp Pure-Rust CAD & BIM SDK Flutter FFI Plugin'
  s.homepage         = 'https://bimwarp.com'
  s.license          = { :type => 'Commercial', :file => '../../../licenses/LICENSE-COMMERCIAL.md' }
  s.author           = { 'Bimwarp' => 'hi@bimwarp.com' }
  s.source           = { :path => '.' }
  s.platform         = :ios, '15.0'
  s.vendored_frameworks = 'Frameworks/BimwarpSDK.xcframework'
  s.pod_target_xcconfig = { 'DEFINES_MODULE' => 'YES' }
end
